
const mongoose = require("mongoose");
const Cow = require("../models/Cow");
const HealthIssue = require("../models/HealthIssue");
const HealthRecord = require("../models/HealthRecord");

const getBangladeshToday = () =>
  new Intl.DateTimeFormat("en-CA", {
    timeZone: "Asia/Dhaka",
    year: "numeric",
    month: "2-digit",
    day: "2-digit"
  }).format(new Date());

const parseDate = (value) => {
  if (typeof value !== "string" ||
      !/^\d{4}-\d{2}-\d{2}$/.test(value)) {
    return null;
  }

  const date = new Date(`${value}T00:00:00.000Z`);

  if (Number.isNaN(date.getTime()) ||
      date.toISOString().slice(0, 10) !== value) {
    return null;
  }

  return date;
};

const hasCowAccess = async (cowId, user) => {
  const filter = { _id: cowId, isActive: true };

  if (user.role === "COW_WORKER") {
    filter.assignedWorker = user.id;
  }

  return Cow.findOne(filter);
};


// ========================================
// 1. REPORT A HEALTH ISSUE
// OWNER AND COW WORKER
// ========================================
exports.createHealthIssue = async (req, res) => {
  try {
    const { cowId, symptoms, severity, observedAt, notes } = req.body;

    if (!cowId || !symptoms || !observedAt) {
      return res.status(400).json({
        success: false,
        message: "Cow, symptoms and observation date are required"
      });
    }

    if (!mongoose.isValidObjectId(cowId)) {
      return res.status(400).json({
        success: false,
        message: "Invalid cow ID"
      });
    }

    const cow = await hasCowAccess(cowId, req.user);

    if (!cow) {
      return res.status(404).json({
        success: false,
        message: "Cow not found or you are not assigned to this cow"
      });
    }

    const date = parseDate(observedAt);

    if (!date || observedAt > getBangladeshToday()) {
      return res.status(400).json({
        success: false,
        message: "Invalid or future observation date"
      });
    }

    const validSeverity = ["LOW", "MEDIUM", "HIGH", "EMERGENCY"];

    const selectedSeverity = severity || "MEDIUM";

    if (!validSeverity.includes(selectedSeverity)) {
      return res.status(400).json({
        success: false,
        message: "Invalid severity"
      });
    }

    const issue = await HealthIssue.create({
      cow: cowId,
      reportedBy: req.user.id,
      symptoms: symptoms.trim(),
      severity: selectedSeverity,
      observedAt: date,
      notes: notes || ""
    });

    const populatedIssue = await HealthIssue.findById(issue._id)
      .populate("cow", "tagId name")
      .populate("reportedBy", "name email");

    res.status(201).json({
      success: true,
      message: "Health issue reported successfully",
      issue: populatedIssue
    });

  } catch (error) {
    console.error("Create health issue error:", error);

    res.status(500).json({
      success: false,
      message: "Failed to report health issue"
    });
  }
};


// ========================================
// 2. GET HEALTH ISSUES
// OWNER: ALL ISSUES
// WORKER: ASSIGNED COWS ONLY
// ========================================
exports.getHealthIssues = async (req, res) => {
  try {
    const {
      cowId,
      status,
      severity,
      page = 1,
      limit = 20
    } = req.query;

    const pageNumber = Math.max(1, parseInt(page, 10) || 1);
    const pageSize = Math.min(100, Math.max(1, parseInt(limit, 10) || 20));

    const filter = {};

    if (req.user.role === "COW_WORKER") {
      const cows = await Cow.find({
        assignedWorker: req.user.id,
        isActive: true
      }).select("_id");

      filter.cow = {
        $in: cows.map(cow => cow._id)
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

    if (status) {
      if (!["REPORTED", "UNDER_REVIEW", "RESOLVED"].includes(status)) {
        return res.status(400).json({
          success: false,
          message: "Invalid issue status"
        });
      }
      filter.status = status;
    }

    if (severity) {
      if (!["LOW", "MEDIUM", "HIGH", "EMERGENCY"].includes(severity)) {
        return res.status(400).json({
          success: false,
          message: "Invalid severity"
        });
      }
      filter.severity = severity;
    }

    const total = await HealthIssue.countDocuments(filter);

    const issues = await HealthIssue.find(filter)
      .populate("cow", "tagId name")
      .populate("reportedBy", "name email role")
      .populate("reviewedBy", "name email")
      .sort({ createdAt: -1 })
      .skip((pageNumber - 1) * pageSize)
      .limit(pageSize);

    res.status(200).json({
      success: true,
      total,
      page: pageNumber,
      pages: Math.ceil(total / pageSize),
      issues
    });

  } catch (error) {
    console.error("Get health issues error:", error);

    res.status(500).json({
      success: false,
      message: "Failed to retrieve health issues"
    });
  }
};


// ========================================
// 3. REVIEW A HEALTH ISSUE
// FARM OWNER ONLY
// ========================================
exports.reviewHealthIssue = async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body;

    if (!mongoose.isValidObjectId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid health issue ID"
      });
    }

    if (!["UNDER_REVIEW", "RESOLVED"].includes(status)) {
      return res.status(400).json({
        success: false,
        message: "Status must be UNDER_REVIEW or RESOLVED"
      });
    }

    const issue = await HealthIssue.findByIdAndUpdate(
      id,
      {
        $set: {
          status,
          reviewedBy: req.user.id,
          reviewedAt: new Date()
        }
      },
      { new: true, runValidators: true }
    )
      .populate("cow", "tagId name")
      .populate("reportedBy", "name email")
      .populate("reviewedBy", "name email");

    if (!issue) {
      return res.status(404).json({
        success: false,
        message: "Health issue not found"
      });
    }

    res.status(200).json({
      success: true,
      message: "Health issue status updated successfully",
      issue
    });

  } catch (error) {
    console.error("Review health issue error:", error);

    res.status(500).json({
      success: false,
      message: "Failed to update health issue"
    });
  }
};


// ========================================
// 4. CREATE HEALTH RECORD
// FARM OWNER ONLY
// ========================================
exports.createHealthRecord = async (req, res) => {
  try {
    const {
      cowId,
      issueId,
      type,
      recordDate,
      diagnosis,
      treatment,
      medication,
      dosage,
      veterinarian,
      nextFollowUp,
      notes,
      cowStatus
    } = req.body;

    if (!cowId || !type || !recordDate) {
      return res.status(400).json({
        success: false,
        message: "Cow, record type and record date are required"
      });
    }

    if (!mongoose.isValidObjectId(cowId)) {
      return res.status(400).json({
        success: false,
        message: "Invalid cow ID"
      });
    }

    const cow = await Cow.findOne({
      _id: cowId,
      isActive: true
    });

    if (!cow) {
      return res.status(404).json({
        success: false,
        message: "Cow not found"
      });
    }

    const validTypes = [
      "EXAMINATION",
      "TREATMENT",
      "VACCINATION",
      "VET_VISIT"
    ];

    if (!validTypes.includes(type)) {
      return res.status(400).json({
        success: false,
        message: "Invalid health record type"
      });
    }

    const date = parseDate(recordDate);

    if (!date || recordDate > getBangladeshToday()) {
      return res.status(400).json({
        success: false,
        message: "Invalid or future record date"
      });
    }

    let linkedIssue = null;

    if (issueId) {
      if (!mongoose.isValidObjectId(issueId)) {
        return res.status(400).json({
          success: false,
          message: "Invalid health issue ID"
        });
      }

      linkedIssue = await HealthIssue.findOne({
        _id: issueId,
        cow: cowId
      });

      if (!linkedIssue) {
        return res.status(404).json({
          success: false,
          message: "Health issue not found for this cow"
        });
      }
    }

    let followUpDate = null;

    if (nextFollowUp) {
      followUpDate = parseDate(nextFollowUp);

      if (!followUpDate) {
        return res.status(400).json({
          success: false,
          message: "Invalid follow-up date"
        });
      }

      if (followUpDate < date) {
        return res.status(400).json({
          success: false,
          message: "Follow-up date cannot be before record date"
        });
      }
    }

    const validCowStatuses = [
      "HEALTHY",
      "UNDER_TREATMENT",
      "QUARANTINED"
    ];

    if (cowStatus && !validCowStatuses.includes(cowStatus)) {
      return res.status(400).json({
        success: false,
        message: "Invalid cow health status"
      });
    }

    const record = await HealthRecord.create({
      cow: cowId,
      issue: issueId || null,
      recordedBy: req.user.id,
      type,
      recordDate: date,
      diagnosis: diagnosis || "",
      treatment: treatment || "",
      medication: medication || "",
      dosage: dosage || "",
      veterinarian: veterinarian || "",
      nextFollowUp: followUpDate,
      notes: notes || ""
    });

    // Update cow status only when explicitly provided
    if (cowStatus) {
      await Cow.findByIdAndUpdate(cowId, {
        $set: { status: cowStatus }
      });
    }

    // Link the record to its issue and mark it under review
    if (linkedIssue && linkedIssue.status !== "RESOLVED") {
      linkedIssue.status = "UNDER_REVIEW";
      linkedIssue.reviewedBy = req.user.id;
      linkedIssue.reviewedAt = new Date();
      await linkedIssue.save();
    }

    const populatedRecord = await HealthRecord.findById(record._id)
      .populate("cow", "tagId name status")
      .populate("issue", "symptoms severity status")
      .populate("recordedBy", "name email");

    res.status(201).json({
      success: true,
      message: "Health record created successfully",
      record: populatedRecord
    });

  } catch (error) {
    console.error("Create health record error:", error);

    res.status(500).json({
      success: false,
      message: "Failed to create health record"
    });
  }
};


// ========================================
// 5. GET HEALTH RECORDS
// OWNER: ALL COWS
// WORKER: ASSIGNED COWS ONLY
// ========================================
exports.getHealthRecords = async (req, res) => {
  try {
    const {
      cowId,
      type,
      startDate,
      endDate,
      page = 1,
      limit = 20
    } = req.query;

    const pageNumber = Math.max(1, parseInt(page, 10) || 1);
    const pageSize = Math.min(100, Math.max(1, parseInt(limit, 10) || 20));

    const filter = {};

    if (req.user.role === "COW_WORKER") {
      const cows = await Cow.find({
        assignedWorker: req.user.id,
        isActive: true
      }).select("_id");

      filter.cow = {
        $in: cows.map(cow => cow._id)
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

    if (type) {
      if (![
        "EXAMINATION",
        "TREATMENT",
        "VACCINATION",
        "VET_VISIT"
      ].includes(type)) {
        return res.status(400).json({
          success: false,
          message: "Invalid health record type"
        });
      }
      filter.type = type;
    }

    if (startDate || endDate) {
      filter.recordDate = {};

      if (startDate) {
        const start = parseDate(startDate);

        if (!start) {
          return res.status(400).json({
            success: false,
            message: "Invalid start date"
          });
        }

        filter.recordDate.$gte = start;
      }

      if (endDate) {
        const end = parseDate(endDate);

        if (!end) {
          return res.status(400).json({
            success: false,
            message: "Invalid end date"
          });
        }

        end.setUTCDate(end.getUTCDate() + 1);
        filter.recordDate.$lt = end;
      }

      if (filter.recordDate.$gte && filter.recordDate.$lt &&
          filter.recordDate.$gte >= filter.recordDate.$lt) {
        return res.status(400).json({
          success: false,
          message: "Start date must be before end date"
        });
      }
    }

    const total = await HealthRecord.countDocuments(filter);

    const records = await HealthRecord.find(filter)
      .populate("cow", "tagId name status")
      .populate("issue", "symptoms severity status")
      .populate("recordedBy", "name email")
      .sort({ recordDate: -1, createdAt: -1 })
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
    console.error("Get health records error:", error);

    res.status(500).json({
      success: false,
      message: "Failed to retrieve health records"
    });
  }
};


// ========================================
// 6. GET HEALTH RECORD BY ID
// ========================================
exports.getHealthRecordById = async (req, res) => {
  try {
    const { id } = req.params;

    if (!mongoose.isValidObjectId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid health record ID"
      });
    }

    const record = await HealthRecord.findById(id)
      .populate("cow", "tagId name assignedWorker status")
      .populate("issue", "symptoms severity status")
      .populate("recordedBy", "name email");

    if (!record) {
      return res.status(404).json({
        success: false,
        message: "Health record not found"
      });
    }

    if (req.user.role === "COW_WORKER" &&
        record.cow.assignedWorker.toString() !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: "You cannot access this health record"
      });
    }

    res.status(200).json({
      success: true,
      record
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: "Failed to retrieve health record"
    });
  }
};
