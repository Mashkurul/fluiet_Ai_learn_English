
const mongoose = require("mongoose");
const Cow = require("../models/Cow");
const User = require("../models/User");

// Validate worker assignment
async function validateWorker(workerId) {
  if (workerId === null || workerId === "") {
    return null;
  }

  if (!mongoose.Types.ObjectId.isValid(workerId)) {
    throw new Error("Invalid worker ID");
  }

  const worker = await User.findOne({
    _id: workerId,
    role: "COW_WORKER",
    isActive: true
  });

  if (!worker) {
    throw new Error("Active Cow Worker not found");
  }

  return worker._id;
}

// ADD COW - Farm Owner only
exports.createCow = async (req, res) => {
  try {
    const {
      tagId,
      name,
      breed,
      gender,
      dateOfBirth,
      weightKg,
      color,
      status,
      assignedWorker,
      notes
    } = req.body;

    if (!tagId || !name || !breed || !gender) {
      return res.status(400).json({
        success: false,
        message: "Tag ID, name, breed and gender are required"
      });
    }

    if (
      weightKg !== undefined &&
      weightKg !== null &&
      (typeof weightKg !== "number" ||
        !Number.isFinite(weightKg) ||
        weightKg <= 0)
    ) {
      return res.status(400).json({
        success: false,
        message: "Weight must be a positive number"
      });
    }

    if (dateOfBirth) {
      const dob = new Date(dateOfBirth);

      if (
        Number.isNaN(dob.getTime()) ||
        dob > new Date()
      ) {
        return res.status(400).json({
          success: false,
          message: "Please provide a valid date of birth"
        });
      }
    }

    const existingCow = await Cow.findOne({
      tagId: tagId.trim().toUpperCase()
    });

    if (existingCow) {
      return res.status(409).json({
        success: false,
        message: "A cow with this Tag ID already exists"
      });
    }

    const workerId = await validateWorker(assignedWorker);

    const cow = await Cow.create({
      tagId,
      name,
      breed,
      gender,
      dateOfBirth,
      weightKg,
      color,
      status,
      assignedWorker: workerId,
      notes
    });

    res.status(201).json({
      success: true,
      message: "Cow added successfully",
      cow
    });

  } catch (error) {
    const duplicate = error.code === 11000;

    res.status(duplicate ? 409 : 400).json({
      success: false,
      message: duplicate
        ? "This Tag ID already exists"
        : error.message
    });
  }
};

// GET ALL COWS
exports.getCows = async (req, res) => {
  try {
    const {
      search = "",
      status,
      breed,
      page = 1,
      limit = 20
    } = req.query;

    const pageNumber = Math.max(1, Number(page) || 1);
    const pageSize = Math.min(100, Math.max(1, Number(limit) || 20));

    const filter = { isActive: true };

    // Cow Workers can only see their assigned cows
    if (req.user.role === "COW_WORKER") {
      filter.assignedWorker = req.user.id;
    }

    if (status) filter.status = status;
    if (breed) {
      filter.breed = { $regex: breed, $options: "i" };
    }

    if (search) {
      const safeSearch = search.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");

      filter.$or = [
        { name: { $regex: safeSearch, $options: "i" } },
        { tagId: { $regex: safeSearch, $options: "i" } }
      ];
    }

    const total = await Cow.countDocuments(filter);

    const cows = await Cow.find(filter)
      .populate("assignedWorker", "name email")
      .sort({ createdAt: -1 })
      .skip((pageNumber - 1) * pageSize)
      .limit(pageSize);

    res.status(200).json({
      success: true,
      total,
      page: pageNumber,
      pages: Math.ceil(total / pageSize),
      cows
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};

// GET SINGLE COW
exports.getCowById = async (req, res) => {
  try {
    if (!mongoose.Types.ObjectId.isValid(req.params.id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid cow ID"
      });
    }

    const filter = {
      _id: req.params.id,
      isActive: true
    };

    if (req.user.role === "COW_WORKER") {
      filter.assignedWorker = req.user.id;
    }

    const cow = await Cow.findOne(filter)
      .populate("assignedWorker", "name email");

    if (!cow) {
      return res.status(404).json({
        success: false,
        message: "Cow not found"
      });
    }

    res.json({
      success: true,
      cow
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};

// UPDATE COW - Farm Owner only
exports.updateCow = async (req, res) => {
  try {
    if (!mongoose.Types.ObjectId.isValid(req.params.id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid cow ID"
      });
    }

    const cow = await Cow.findOne({
      _id: req.params.id,
      isActive: true
    });

    if (!cow) {
      return res.status(404).json({
        success: false,
        message: "Cow not found"
      });
    }

    const allowedFields = [
      "tagId",
      "name",
      "breed",
      "gender",
      "dateOfBirth",
      "weightKg",
      "color",
      "status",
      "assignedWorker",
      "notes"
    ];

    for (const field of allowedFields) {
      if (Object.prototype.hasOwnProperty.call(req.body, field)) {
        cow[field] = req.body[field];
      }
    }

    if (req.body.assignedWorker !== undefined) {
      cow.assignedWorker = await validateWorker(
        req.body.assignedWorker
      );
    }

    await cow.save();

    res.json({
      success: true,
      message: "Cow updated successfully",
      cow
    });

  } catch (error) {
    res.status(error.code === 11000 ? 409 : 400).json({
      success: false,
      message: error.code === 11000
        ? "This Tag ID already exists"
        : error.message
    });
  }
};

// ARCHIVE COW - Farm Owner only
exports.archiveCow = async (req, res) => {
  try {
    if (!mongoose.Types.ObjectId.isValid(req.params.id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid cow ID"
      });
    }

    const cow = await Cow.findOneAndUpdate(
      {
        _id: req.params.id,
        isActive: true
      },
      { isActive: false },
      { new: true }
    );

    if (!cow) {
      return res.status(404).json({
        success: false,
        message: "Cow not found"
      });
    }

    res.json({
      success: true,
      message: "Cow archived successfully"
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: error.message
    });
  }
};
