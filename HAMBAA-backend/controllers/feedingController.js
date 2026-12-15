
const mongoose = require("mongoose");
const Cow = require("../models/Cow");
const Feed = require("../models/Feed");
const FeedingRecord = require("../models/FeedingRecord");

// Get today's date in Bangladesh
const getBangladeshToday = () => {
  return new Intl.DateTimeFormat("en-CA", {
    timeZone: "Asia/Dhaka",
    year: "numeric",
    month: "2-digit",
    day: "2-digit"
  }).format(new Date());
};

// Validate YYYY-MM-DD and convert to UTC midnight
const parseDate = (date) => {
  if (typeof date !== "string" ||
      !/^\d{4}-\d{2}-\d{2}$/.test(date)) {
    return null;
  }

  const parsed = new Date(`${date}T00:00:00.000Z`);

  if (Number.isNaN(parsed.getTime()) ||
      parsed.toISOString().slice(0, 10) !== date) {
    return null;
  }

  return parsed;
};


// ========================================
// 1. CREATE FEEDING RECORD
// FARM OWNER AND COW WORKER
// ========================================
exports.createFeedingRecord = async (req, res) => {
  const session = await mongoose.startSession();

  try {
    const { cowId, feedId, date, quantity, notes } = req.body;

    if (!cowId || !feedId || !date || quantity === undefined) {
      return res.status(400).json({
        success: false,
        message: "Cow, feed, date and quantity are required"
      });
    }

    if (!mongoose.isValidObjectId(cowId) ||
        !mongoose.isValidObjectId(feedId)) {
      return res.status(400).json({
        success: false,
        message: "Invalid cow ID or feed ID"
      });
    }

    const feedingDate = parseDate(date);

    if (!feedingDate) {
      return res.status(400).json({
        success: false,
        message: "Date must be a valid YYYY-MM-DD date"
      });
    }

    if (date > getBangladeshToday()) {
      return res.status(400).json({
        success: false,
        message: "Future feeding records are not allowed"
      });
    }

    const feedingQuantity = Number(quantity);

    if (!Number.isFinite(feedingQuantity) || feedingQuantity <= 0) {
      return res.status(400).json({
        success: false,
        message: "Quantity must be greater than zero"
      });
    }

    // Verify cow access
    const cowFilter = {
      _id: cowId,
      isActive: true
    };

    if (req.user.role === "COW_WORKER") {
      cowFilter.assignedWorker = req.user.id;
    }

    const cow = await Cow.findOne(cowFilter);

    if (!cow) {
      return res.status(404).json({
        success: false,
        message: "Cow not found or you are not assigned to this cow"
      });
    }

    const feed = await Feed.findOne({
      _id: feedId,
      isActive: true
    });

    if (!feed) {
      return res.status(404).json({
        success: false,
        message: "Feed not found or inactive"
      });
    }

    let savedRecord;

    // Deduct stock and create record together
    await session.withTransaction(async () => {
      const updatedFeed = await Feed.findOneAndUpdate(
        {
          _id: feedId,
          isActive: true,
          stockQuantity: { $gte: feedingQuantity }
        },
        {
          $inc: { stockQuantity: -feedingQuantity }
        },
        {
          new: true,
          session
        }
      );

      if (!updatedFeed) {
        const currentFeed = await Feed.findById(feedId).session(session);

        if (!currentFeed || !currentFeed.isActive) {
          throw new Error("FEED_NOT_FOUND");
        }

        throw new Error("INSUFFICIENT_STOCK");
      }

      const records = await FeedingRecord.create(
        [{
          cow: cowId,
          feed: feedId,
          recordedBy: req.user.id,
          date: feedingDate,
          quantity: feedingQuantity,
          notes: notes || ""
        }],
        { session }
      );

      savedRecord = records[0];
    });

    const populatedRecord = await FeedingRecord.findById(savedRecord._id)
      .populate("cow", "tagId name")
      .populate("feed", "name category unit")
      .populate("recordedBy", "name email");

    res.status(201).json({
      success: true,
      message: "Feeding record saved and feed stock deducted successfully",
      record: populatedRecord
    });

  } catch (error) {
    if (error.message === "INSUFFICIENT_STOCK") {
      return res.status(400).json({
        success: false,
        message: "Insufficient feed stock"
      });
    }

    if (error.message === "FEED_NOT_FOUND") {
      return res.status(404).json({
        success: false,
        message: "Feed not found or inactive"
      });
    }

    console.error("Create feeding record error:", error);

    res.status(500).json({
      success: false,
      message: "Failed to save feeding record"
    });

  } finally {
    await session.endSession();
  }
};


// ========================================
// 2. GET ALL FEEDING RECORDS
// OWNER: ALL COWS
// WORKER: ASSIGNED COWS ONLY
// ========================================
exports.getFeedingRecords = async (req, res) => {
  try {
    const {
      cowId,
      feedId,
      date,
      startDate,
      endDate,
      page = 1,
      limit = 20
    } = req.query;

    const pageNumber = Math.max(1, parseInt(page, 10) || 1);
    const pageSize = Math.min(100, Math.max(1, parseInt(limit, 10) || 20));

    const filter = {};

    if (req.user.role === "COW_WORKER") {
      const assignedCows = await Cow.find({
        assignedWorker: req.user.id,
        isActive: true
      }).select("_id");

      filter.cow = {
        $in: assignedCows.map(cow => cow._id)
      };
    }

    if (cowId) {
      if (!mongoose.isValidObjectId(cowId)) {
        return res.status(400).json({
          success: false,
          message: "Invalid cow ID"
        });
      }

      if (req.user.role === "COW_WORKER" &&
          !filter.cow.$in.some(id => id.toString() === cowId)) {
        return res.status(403).json({
          success: false,
          message: "You are not assigned to this cow"
        });
      }

      filter.cow = cowId;
    }

    if (feedId) {
      if (!mongoose.isValidObjectId(feedId)) {
        return res.status(400).json({
          success: false,
          message: "Invalid feed ID"
        });
      }

      filter.feed = feedId;
    }

    if (date) {
      const parsed = parseDate(date);

      if (!parsed) {
        return res.status(400).json({
          success: false,
          message: "Invalid date. Use YYYY-MM-DD"
        });
      }

      filter.date = parsed;
    } else if (startDate || endDate) {
      filter.date = {};

      if (startDate) {
        const parsedStart = parseDate(startDate);

        if (!parsedStart) {
          return res.status(400).json({
            success: false,
            message: "Invalid start date"
          });
        }

        filter.date.$gte = parsedStart;
      }

      if (endDate) {
        const parsedEnd = parseDate(endDate);

        if (!parsedEnd) {
          return res.status(400).json({
            success: false,
            message: "Invalid end date"
          });
        }

        parsedEnd.setUTCDate(parsedEnd.getUTCDate() + 1);
        filter.date.$lt = parsedEnd;
      }

      if (filter.date.$gte && filter.date.$lt &&
          filter.date.$gte >= filter.date.$lt) {
        return res.status(400).json({
          success: false,
          message: "Start date must be before end date"
        });
      }
    }

    const total = await FeedingRecord.countDocuments(filter);

    const records = await FeedingRecord.find(filter)
      .populate("cow", "tagId name")
      .populate("feed", "name category unit")
      .populate("recordedBy", "name email")
      .sort({ date: -1, createdAt: -1 })
      .skip((pageNumber - 1) * pageSize)
      .limit(pageSize);

    res.status(200).json({
      success: true,
      total,
      page: pageNumber,
      pages: Math.ceil(total / pageSize),
      records
    });

  } catch (error) {
    console.error("Get feeding records error:", error);

    res.status(500).json({
      success: false,
      message: "Failed to retrieve feeding records"
    });
  }
};


// ========================================
// 3. GET ONE FEEDING RECORD
// ========================================
exports.getFeedingRecordById = async (req, res) => {
  try {
    const { id } = req.params;

    if (!mongoose.isValidObjectId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid feeding record ID"
      });
    }

    const record = await FeedingRecord.findById(id)
      .populate("cow", "tagId name assignedWorker")
      .populate("feed", "name category unit")
      .populate("recordedBy", "name email");

    if (!record) {
      return res.status(404).json({
        success: false,
        message: "Feeding record not found"
      });
    }

    if (req.user.role === "COW_WORKER" &&
        record.cow.assignedWorker.toString() !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: "You cannot access this feeding record"
      });
    }

    res.status(200).json({
      success: true,
      record
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: "Failed to retrieve feeding record"
    });
  }
};


// ========================================
// 4. DAILY FEEDING SUMMARY
// OWNER ONLY
// ========================================
exports.getDailyFeedingSummary = async (req, res) => {
  try {
    const date = req.query.date || getBangladeshToday();
    const parsedDate = parseDate(date);

    if (!parsedDate) {
      return res.status(400).json({
        success: false,
        message: "Invalid date. Use YYYY-MM-DD"
      });
    }

    const nextDate = new Date(parsedDate);
    nextDate.setUTCDate(nextDate.getUTCDate() + 1);

    const summary = await FeedingRecord.aggregate([
      {
        $match: {
          date: {
            $gte: parsedDate,
            $lt: nextDate
          }
        }
      },
      {
        $group: {
          _id: "$feed",
          totalQuantity: { $sum: "$quantity" },
          recordCount: { $sum: 1 }
        }
      },
      {
        $lookup: {
          from: "feeds",
          localField: "_id",
          foreignField: "_id",
          as: "feedInfo"
        }
      },
      {
        $unwind: "$feedInfo"
      },
      {
        $project: {
          _id: 0,
          feedId: "$_id",
          feedName: "$feedInfo.name",
          unit: "$feedInfo.unit",
          totalQuantity: 1,
          recordCount: 1
        }
      },
      {
        $sort: { feedName: 1 }
      }
    ]);

    const totalRecords = summary.reduce(
      (sum, item) => sum + item.recordCount,
      0
    );

    res.status(200).json({
      success: true,
      date,
      totalRecords,
      summary
    });

  } catch (error) {
    console.error("Daily feeding summary error:", error);

    res.status(500).json({
      success: false,
      message: "Failed to generate daily feeding summary"
    });
  }
};
