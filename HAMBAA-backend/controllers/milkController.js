
const mongoose = require("mongoose");
const MilkRecord = require("../models/MilkRecord");
const Cow = require("../models/Cow");

// Record milk production
exports.createMilkRecord = async (req, res) => {
  try {
    const {
      cowId,
      date,
      session,
      quantityLiters,
      notes
    } = req.body;

    if (!cowId || !date || !session ||
        quantityLiters === undefined) {
      return res.status(400).json({
        success: false,
        message: "Cow, date, session and quantity are required"
      });
    }

    if (!mongoose.Types.ObjectId.isValid(cowId)) {
      return res.status(400).json({
        success: false,
        message: "Invalid cow ID"
      });
    }

    if (!["MORNING", "EVENING"].includes(session)) {
      return res.status(400).json({
        success: false,
        message: "Session must be MORNING or EVENING"
      });
    }

    if (
      typeof quantityLiters !== "number" ||
      !Number.isFinite(quantityLiters) ||
      quantityLiters <= 0
    ) {
      return res.status(400).json({
        success: false,
        message: "Milk quantity must be greater than zero"
      });
    }

    // Accept a date-only value and normalize it to UTC midnight
    if (
      typeof date !== "string" ||
      !/^\d{4}-\d{2}-\d{2}$/.test(date)
    ) {
      return res.status(400).json({
        success: false,
        message: "Date must use YYYY-MM-DD format"
      });
    }

    const recordDate = new Date(`${date}T00:00:00.000Z`);

    if (
      Number.isNaN(recordDate.getTime()) ||
      recordDate.toISOString().slice(0, 10) !== date
    ) {
      return res.status(400).json({
        success: false,
        message: "Invalid calendar date"
      });
    }

    const todayInBangladesh = new Intl.DateTimeFormat("en-CA", {
      timeZone: "Asia/Dhaka",
      year: "numeric",
      month: "2-digit",
      day: "2-digit"
    }).format(new Date());

    if (date > todayInBangladesh) {
      return res.status(400).json({
        success: false,
        message: "Future milk records are not allowed"
      });
    }

    const cow = await Cow.findOne({
      _id: cowId,
      isActive: true
    });

    if (!cow) {
      return res.status(404).json({
        success: false,
        message: "Active cow not found"
      });
    }

    // Worker can only record milk for assigned cows
    if (
      req.user.role === "COW_WORKER" &&
      String(cow.assignedWorker) !== req.user.id
    ) {
      return res.status(403).json({
        success: false,
        message: "This cow is not assigned to you"
      });
    }

    const record = await MilkRecord.create({
      cow: cowId,
      recordedBy: req.user.id,
      date: recordDate,
      session,
      quantityLiters,
      notes
    });

    await record.populate("cow", "tagId name");
    await record.populate("recordedBy", "name email");

    res.status(201).json({
      success: true,
      message: "Milk record saved successfully",
      record
    });

  } catch (error) {
    if (error.code === 11000) {
      return res.status(409).json({
        success: false,
        message: "Milk record already exists for this cow, date and session"
      });
    }

    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};

// Get milk records
exports.getMilkRecords = async (req, res) => {
  try {
    const {
      cowId,
      date,
      session,
      startDate,
      endDate,
      page = 1,
      limit = 20
    } = req.query;

    const pageNumber = Math.max(1, Number(page) || 1);
    const pageSize = Math.min(100, Math.max(1, Number(limit) || 20));

    const filter = {};

    if (cowId) {
      if (!mongoose.Types.ObjectId.isValid(cowId)) {
        return res.status(400).json({
          success: false,
          message: "Invalid cow ID"
        });
      }

      filter.cow = cowId;
    }

    if (session) {
      if (!["MORNING", "EVENING"].includes(session)) {
        return res.status(400).json({
          success: false,
          message: "Invalid session"
        });
      }

      filter.session = session;
    }

    if (date) {
      if (!/^\d{4}-\d{2}-\d{2}$/.test(date)) {
        return res.status(400).json({
          success: false,
          message: "Date must use YYYY-MM-DD format"
        });
      }

      const day = new Date(`${date}T00:00:00.000Z`);

      if (
        Number.isNaN(day.getTime()) ||
        day.toISOString().slice(0, 10) !== date
      ) {
        return res.status(400).json({
          success: false,
          message: "Invalid date"
        });
      }

      filter.date = day;
    } else if (startDate || endDate) {
      filter.date = {};

      if (startDate) {
        const start = new Date(`${startDate}T00:00:00.000Z`);

        if (
          !/^\d{4}-\d{2}-\d{2}$/.test(startDate) ||
          Number.isNaN(start.getTime()) ||
          start.toISOString().slice(0, 10) !== startDate
        ) {
          return res.status(400).json({
            success: false,
            message: "Invalid start date"
          });
        }

        filter.date.$gte = start;
      }

      if (endDate) {
        const end = new Date(`${endDate}T00:00:00.000Z`);

        if (
          !/^\d{4}-\d{2}-\d{2}$/.test(endDate) ||
          Number.isNaN(end.getTime()) ||
          end.toISOString().slice(0, 10) !== endDate
        ) {
          return res.status(400).json({
            success: false,
            message: "Invalid end date"
          });
        }

        end.setUTCDate(end.getUTCDate() + 1);
        filter.date.$lt = end;
      }
    }

    // Worker only sees records for assigned cows
    if (req.user.role === "COW_WORKER") {
      const assignedCows = await Cow.find({
        assignedWorker: req.user.id
      }).select("_id");

      filter.cow = {
        $in: assignedCows.map(cow => cow._id)
      };
    }

    const total = await MilkRecord.countDocuments(filter);

    const records = await MilkRecord.find(filter)
      .populate("cow", "tagId name breed")
      .populate("recordedBy", "name email")
      .sort({ date: -1, createdAt: -1 })
      .skip((pageNumber - 1) * pageSize)
      .limit(pageSize);

    res.json({
      success: true,
      total,
      page: pageNumber,
      pages: Math.ceil(total / pageSize),
      records
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};

// Get a single milk record
exports.getMilkRecordById = async (req, res) => {
  try {
    if (!mongoose.Types.ObjectId.isValid(req.params.id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid record ID"
      });
    }

    const record = await MilkRecord.findById(req.params.id)
      .populate("cow", "tagId name breed assignedWorker")
      .populate("recordedBy", "name email");

    if (!record) {
      return res.status(404).json({
        success: false,
        message: "Milk record not found"
      });
    }

    if (
      req.user.role === "COW_WORKER" &&
      String(record.cow.assignedWorker) !== req.user.id
    ) {
      return res.status(403).json({
        success: false,
        message: "You cannot access this record"
      });
    }

    res.json({
      success: true,
      record
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};

// Owner daily summary
exports.getDailySummary = async (req, res) => {
  try {
    const date = req.query.date ||
      new Date().toISOString().slice(0, 10);

    if (!/^\d{4}-\d{2}-\d{2}$/.test(date)) {
      return res.status(400).json({
        success: false,
        message: "Date must use YYYY-MM-DD format"
      });
    }

    const day = new Date(`${date}T00:00:00.000Z`);

    if (
      Number.isNaN(day.getTime()) ||
      day.toISOString().slice(0, 10) !== date
    ) {
      return res.status(400).json({
        success: false,
        message: "Invalid date"
      });
    }

    const summary = await MilkRecord.aggregate([
      { $match: { date: day } },
      {
        $group: {
          _id: "$session",
          totalLiters: { $sum: "$quantityLiters" },
          recordCount: { $sum: 1 }
        }
      }
    ]);

    const result = {
      morningLiters: 0,
      eveningLiters: 0,
      totalLiters: 0,
      recordCount: 0
    };

    summary.forEach(item => {
      if (item._id === "MORNING") {
        result.morningLiters = item.totalLiters;
      }

      if (item._id === "EVENING") {
        result.eveningLiters = item.totalLiters;
      }

      result.recordCount += item.recordCount;
    });

    result.totalLiters =
      result.morningLiters + result.eveningLiters;

    res.json({
      success: true,
      date,
      summary: result
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};

// Owner monthly summary
exports.getMonthlySummary = async (req, res) => {
  try {
    const year = Number(req.query.year);
    const month = Number(req.query.month);

    if (
      !Number.isInteger(year) ||
      year < 2000 ||
      year > 2100 ||
      !Number.isInteger(month) ||
      month < 1 ||
      month > 12
    ) {
      return res.status(400).json({
        success: false,
        message: "Provide a valid year and month (1-12)"
      });
    }

    const start = new Date(Date.UTC(year, month - 1, 1));
    const end = new Date(Date.UTC(year, month, 1));

    const summary = await MilkRecord.aggregate([
      {
        $match: {
          date: { $gte: start, $lt: end }
        }
      },
      {
        $group: {
          _id: "$session",
          totalLiters: { $sum: "$quantityLiters" },
          recordCount: { $sum: 1 }
        }
      }
    ]);

    const result = {
      morningLiters: 0,
      eveningLiters: 0,
      totalLiters: 0,
      recordCount: 0
    };

    summary.forEach(item => {
      if (item._id === "MORNING") {
        result.morningLiters = item.totalLiters;
      }

      if (item._id === "EVENING") {
        result.eveningLiters = item.totalLiters;
      }

      result.recordCount += item.recordCount;
    });

    result.totalLiters =
      result.morningLiters + result.eveningLiters;

    res.json({
      success: true,
      year,
      month,
      summary: result
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};
