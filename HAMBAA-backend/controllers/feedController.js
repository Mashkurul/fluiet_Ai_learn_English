
const Feed = require("../models/Feed");

// ========================================
// 1. ADD NEW FEED
// FARM OWNER ONLY
// ========================================
exports.createFeed = async (req, res) => {
  try {
    const {
      name,
      category,
      unit,
      stockQuantity,
      lowStockThreshold,
      supplier,
      notes
    } = req.body;

    if (!name || !category || stockQuantity === undefined) {
      return res.status(400).json({
        success: false,
        message: "Name, category and stock quantity are required"
      });
    }

    const validCategories = [
      "ROUGHAGE",
      "CONCENTRATE",
      "SUPPLEMENT",
      "OTHER"
    ];

    const validUnits = ["KG", "GRAM", "LITER", "ML", "BAG"];

    if (!validCategories.includes(category)) {
      return res.status(400).json({
        success: false,
        message: "Invalid feed category"
      });
    }

    const selectedUnit = unit || "KG";

    if (!validUnits.includes(selectedUnit)) {
      return res.status(400).json({
        success: false,
        message: "Invalid feed unit"
      });
    }

    const quantity = Number(stockQuantity);
    const threshold = Number(lowStockThreshold ?? 5);

    if (!Number.isFinite(quantity) || quantity < 0 ||
        !Number.isFinite(threshold) || threshold < 0) {
      return res.status(400).json({
        success: false,
        message: "Stock and threshold must be valid non-negative numbers"
      });
    }

    const existingFeed = await Feed.findOne({
      name: { $regex: `^${name.trim().replace(/[.*+?^${}()|[\]\\]/g, "\\$&")}$`, $options: "i" },
      isActive: true
    });

    if (existingFeed) {
      return res.status(409).json({
        success: false,
        message: "This feed already exists"
      });
    }

    const feed = await Feed.create({
      name,
      category,
      unit: selectedUnit,
      stockQuantity: quantity,
      lowStockThreshold: threshold,
      supplier,
      notes
    });

    res.status(201).json({
      success: true,
      message: "Feed added successfully",
      feed
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};


// ========================================
// 2. GET ALL FEEDS
// FARM OWNER AND COW WORKER
// ========================================
exports.getFeeds = async (req, res) => {
  try {
    const {
      search,
      category,
      lowStock,
      page = 1,
      limit = 20
    } = req.query;

    const pageNumber = Math.max(1, parseInt(page, 10) || 1);
    const pageSize = Math.min(100, Math.max(1, parseInt(limit, 10) || 20));

    const filter = { isActive: true };

    if (search) {
      filter.name = { $regex: search, $options: "i" };
    }

    if (category) {
      filter.category = category;
    }

    if (lowStock === "true") {
      filter.$expr = {
        $lte: ["$stockQuantity", "$lowStockThreshold"]
      };
    }

    const total = await Feed.countDocuments(filter);

    const feeds = await Feed.find(filter)
      .sort({ name: 1 })
      .skip((pageNumber - 1) * pageSize)
      .limit(pageSize);

    res.status(200).json({
      success: true,
      total,
      page: pageNumber,
      pages: Math.ceil(total / pageSize),
      feeds
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};


// ========================================
// 3. UPDATE FEED INFORMATION
// FARM OWNER ONLY
// ========================================
exports.updateFeed = async (req, res) => {
  try {
    const { id } = req.params;

    const allowedFields = [
      "name",
      "category",
      "unit",
      "lowStockThreshold",
      "supplier",
      "notes"
    ];

    const updates = {};

    for (const field of allowedFields) {
      if (req.body[field] !== undefined) {
        updates[field] = req.body[field];
      }
    }

    if (Object.keys(updates).length === 0) {
      return res.status(400).json({
        success: false,
        message: "No valid fields provided for update"
      });
    }

    if (updates.category &&
        !["ROUGHAGE", "CONCENTRATE", "SUPPLEMENT", "OTHER"].includes(updates.category)) {
      return res.status(400).json({
        success: false,
        message: "Invalid feed category"
      });
    }

    if (updates.unit &&
        !["KG", "GRAM", "LITER", "ML", "BAG"].includes(updates.unit)) {
      return res.status(400).json({
        success: false,
        message: "Invalid feed unit"
      });
    }

    if (updates.lowStockThreshold !== undefined) {
      updates.lowStockThreshold = Number(updates.lowStockThreshold);

      if (!Number.isFinite(updates.lowStockThreshold) ||
          updates.lowStockThreshold < 0) {
        return res.status(400).json({
          success: false,
          message: "Invalid low stock threshold"
        });
      }
    }

    if (updates.name !== undefined) {
      updates.name = updates.name.trim();

      if (!updates.name) {
        return res.status(400).json({
          success: false,
          message: "Feed name cannot be empty"
        });
      }
    }

    const feed = await Feed.findOneAndUpdate(
      { _id: id, isActive: true },
      { $set: updates },
      { new: true, runValidators: true }
    );

    if (!feed) {
      return res.status(404).json({
        success: false,
        message: "Feed not found"
      });
    }

    res.status(200).json({
      success: true,
      message: "Feed updated successfully",
      feed
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};


// ========================================
// 4. RESTOCK FEED
// FARM OWNER ONLY
// ========================================
exports.restockFeed = async (req, res) => {
  try {
    const { id } = req.params;
    const quantity = Number(req.body.quantity);

    if (!Number.isFinite(quantity) || quantity <= 0) {
      return res.status(400).json({
        success: false,
        message: "Restock quantity must be greater than zero"
      });
    }

    const feed = await Feed.findOneAndUpdate(
      { _id: id, isActive: true },
      { $inc: { stockQuantity: quantity } },
      { new: true, runValidators: true }
    );

    if (!feed) {
      return res.status(404).json({
        success: false,
        message: "Feed not found"
      });
    }

    res.status(200).json({
      success: true,
      message: "Feed stock updated successfully",
      feed
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};


// ========================================
// 5. ARCHIVE FEED
// FARM OWNER ONLY
// ========================================
exports.archiveFeed = async (req, res) => {
  try {
    const { id } = req.params;

    const feed = await Feed.findOneAndUpdate(
      { _id: id, isActive: true },
      { $set: { isActive: false } },
      { new: true }
    );

    if (!feed) {
      return res.status(404).json({
        success: false,
        message: "Feed not found"
      });
    }

    res.status(200).json({
      success: true,
      message: "Feed archived successfully"
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};
