
const mongoose = require("mongoose");

const CleaningTask = require("../models/CleaningTask");
const SanitationReport = require("../models/SanitationReport");
const User = require("../models/User");

const AREAS = [
  "COW_SHED",
  "FEED_STORAGE",
  "MILKING_AREA",
  "WATER_AREA",
  "WASTE_AREA",
  "OTHER",
];

const STATUSES = ["PENDING", "IN_PROGRESS", "COMPLETED"];
const PRIORITIES = ["LOW", "MEDIUM", "HIGH"];

const isValidId = (id) => mongoose.Types.ObjectId.isValid(id);

const isValidDate = (value) => {
  return value && !Number.isNaN(new Date(value).getTime());
};

// --------------------------------------------------
// 1. CREATE CLEANING TASK (FARM OWNER)
// POST /api/cleaning/tasks
// --------------------------------------------------
exports.createCleaningTask = async (req, res) => {
  try {
    const {
      title,
      description,
      area,
      assignedTo,
      scheduledDate,
      dueDate,
      priority,
    } = req.body;

    if (
      !title ||
      !area ||
      !assignedTo ||
      !scheduledDate ||
      !dueDate
    ) {
      return res.status(400).json({
        success: false,
        message: "Title, area, cleaner, scheduled date and due date are required.",
      });
    }

    if (!AREAS.includes(area)) {
      return res.status(400).json({
        success: false,
        message: "Invalid cleaning area.",
      });
    }

    if (priority && !PRIORITIES.includes(priority)) {
      return res.status(400).json({
        success: false,
        message: "Invalid priority.",
      });
    }

    if (!isValidId(assignedTo)) {
      return res.status(400).json({
        success: false,
        message: "Invalid cleaner ID.",
      });
    }

    if (!isValidDate(scheduledDate) || !isValidDate(dueDate)) {
      return res.status(400).json({
        success: false,
        message: "Please provide valid scheduled and due dates.",
      });
    }

    const scheduled = new Date(scheduledDate);
    const due = new Date(dueDate);

    if (due < scheduled) {
      return res.status(400).json({
        success: false,
        message: "Due date cannot be earlier than scheduled date.",
      });
    }

    const cleaner = await User.findOne({
      _id: assignedTo,
      role: "CLEANER",
      isActive: true,
    });

    if (!cleaner) {
      return res.status(404).json({
        success: false,
        message: "Active Cleaner not found.",
      });
    }

    const task = await CleaningTask.create({
      title: title.trim(),
      description,
      area,
      assignedTo,
      createdBy: req.user.id,
      scheduledDate: scheduled,
      dueDate: due,
      priority: priority || "MEDIUM",
    });

    const populatedTask = await CleaningTask.findById(task._id)
      .populate("assignedTo", "name email role")
      .populate("createdBy", "name email role");

    return res.status(201).json({
      success: true,
      message: "Cleaning task created successfully.",
      task: populatedTask,
    });
  } catch (error) {
    console.error("Create cleaning task error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to create cleaning task.",
    });
  }
};

// --------------------------------------------------
// 2. GET CLEANING TASKS
// Owner: all tasks
// Cleaner: assigned tasks only
// GET /api/cleaning/tasks
// --------------------------------------------------
exports.getCleaningTasks = async (req, res) => {
  try {
    const {
      status,
      area,
      priority,
      assignedTo,
      fromDate,
      toDate,
      page = 1,
      limit = 20,
    } = req.query;

    const filter = { isActive: true };

    if (req.user.role === "CLEANER") {
      filter.assignedTo = req.user.id;
    } else if (req.user.role === "FARM_OWNER") {
      if (assignedTo) {
        if (!isValidId(assignedTo)) {
          return res.status(400).json({
            success: false,
            message: "Invalid assignedTo ID.",
          });
        }

        filter.assignedTo = assignedTo;
      }
    }

    if (status) {
      if (!STATUSES.includes(status)) {
        return res.status(400).json({
          success: false,
          message: "Invalid task status.",
        });
      }

      filter.status = status;
    }

    if (area) {
      if (!AREAS.includes(area)) {
        return res.status(400).json({
          success: false,
          message: "Invalid cleaning area.",
        });
      }

      filter.area = area;
    }

    if (priority) {
      if (!PRIORITIES.includes(priority)) {
        return res.status(400).json({
          success: false,
          message: "Invalid priority.",
        });
      }

      filter.priority = priority;
    }

    if (fromDate || toDate) {
      filter.scheduledDate = {};

      if (fromDate) {
        if (!isValidDate(fromDate)) {
          return res.status(400).json({
            success: false,
            message: "Invalid fromDate.",
          });
        }

        filter.scheduledDate.$gte = new Date(fromDate);
      }

      if (toDate) {
        if (!isValidDate(toDate)) {
          return res.status(400).json({
            success: false,
            message: "Invalid toDate.",
          });
        }

        filter.scheduledDate.$lte = new Date(toDate);
      }
    }

    const pageNumber = Math.max(parseInt(page, 10) || 1, 1);
    const pageLimit = Math.min(
      Math.max(parseInt(limit, 10) || 20, 1),
      100
    );

    const skip = (pageNumber - 1) * pageLimit;

    const [tasks, total] = await Promise.all([
      CleaningTask.find(filter)
        .populate("assignedTo", "name email role")
        .populate("createdBy", "name email role")
        .sort({ scheduledDate: 1, createdAt: -1 })
        .skip(skip)
        .limit(pageLimit),

      CleaningTask.countDocuments(filter),
    ]);

    const today = new Date();

    const result = tasks.map((task) => {
      const item = task.toObject();

      item.isOverdue =
        item.status !== "COMPLETED" &&
        new Date(item.dueDate) < today;

      return item;
    });

    return res.status(200).json({
      success: true,
      total,
      page: pageNumber,
      pages: Math.ceil(total / pageLimit),
      tasks: result,
    });
  } catch (error) {
    console.error("Get cleaning tasks error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to retrieve cleaning tasks.",
    });
  }
};

// --------------------------------------------------
// 3. GET SINGLE CLEANING TASK
// GET /api/cleaning/tasks/:id
// --------------------------------------------------
exports.getCleaningTaskById = async (req, res) => {
  try {
    const { id } = req.params;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid task ID.",
      });
    }

    const task = await CleaningTask.findOne({
      _id: id,
      isActive: true,
    })
      .populate("assignedTo", "name email role")
      .populate("createdBy", "name email role");

    if (!task) {
      return res.status(404).json({
        success: false,
        message: "Cleaning task not found.",
      });
    }

    if (
      req.user.role === "CLEANER" &&
      task.assignedTo._id.toString() !== req.user.id
    ) {
      return res.status(403).json({
        success: false,
        message: "You can only view your assigned tasks.",
      });
    }

    const result = task.toObject();

    result.isOverdue =
      result.status !== "COMPLETED" &&
      new Date(result.dueDate) < new Date();

    return res.status(200).json({
      success: true,
      task: result,
    });
  } catch (error) {
    console.error("Get cleaning task error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to retrieve cleaning task.",
    });
  }
};

// --------------------------------------------------
// 4. UPDATE CLEANING TASK (FARM OWNER)
// PUT /api/cleaning/tasks/:id
// --------------------------------------------------
exports.updateCleaningTask = async (req, res) => {
  try {
    const { id } = req.params;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid task ID.",
      });
    }

    const task = await CleaningTask.findOne({
      _id: id,
      isActive: true,
    });

    if (!task) {
      return res.status(404).json({
        success: false,
        message: "Cleaning task not found.",
      });
    }

    const allowedFields = [
      "title",
      "description",
      "area",
      "assignedTo",
      "scheduledDate",
      "dueDate",
      "priority",
    ];

    for (const field of allowedFields) {
      if (req.body[field] === undefined) continue;

      if (field === "title") {
        if (!String(req.body.title).trim()) {
          return res.status(400).json({
            success: false,
            message: "Title cannot be empty.",
          });
        }

        task.title = String(req.body.title).trim();
      } else if (field === "area") {
        if (!AREAS.includes(req.body.area)) {
          return res.status(400).json({
            success: false,
            message: "Invalid cleaning area.",
          });
        }

        task.area = req.body.area;
      } else if (field === "priority") {
        if (!PRIORITIES.includes(req.body.priority)) {
          return res.status(400).json({
            success: false,
            message: "Invalid priority.",
          });
        }

        task.priority = req.body.priority;
      } else if (field === "assignedTo") {
        if (!isValidId(req.body.assignedTo)) {
          return res.status(400).json({
            success: false,
            message: "Invalid cleaner ID.",
          });
        }

        const cleaner = await User.findOne({
          _id: req.body.assignedTo,
          role: "CLEANER",
          isActive: true,
        });

        if (!cleaner) {
          return res.status(404).json({
            success: false,
            message: "Active Cleaner not found.",
          });
        }

        task.assignedTo = req.body.assignedTo;
      } else if (
        field === "scheduledDate" ||
        field === "dueDate"
      ) {
        if (!isValidDate(req.body[field])) {
          return res.status(400).json({
            success: false,
            message: `Invalid ${field}.`,
          });
        }

        task[field] = new Date(req.body[field]);
      } else {
        task[field] = req.body[field];
      }
    }

    if (task.dueDate < task.scheduledDate) {
      return res.status(400).json({
        success: false,
        message: "Due date cannot be earlier than scheduled date.",
      });
    }

    if (task.status === "COMPLETED") {
      return res.status(400).json({
        success: false,
        message: "Completed tasks cannot be edited.",
      });
    }

    await task.save();

    const updatedTask = await CleaningTask.findById(task._id)
      .populate("assignedTo", "name email role")
      .populate("createdBy", "name email role");

    return res.status(200).json({
      success: true,
      message: "Cleaning task updated successfully.",
      task: updatedTask,
    });
  } catch (error) {
    console.error("Update cleaning task error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to update cleaning task.",
    });
  }
};

// --------------------------------------------------
// 5. UPDATE TASK STATUS (CLEANER)
// PATCH /api/cleaning/tasks/:id/status
// --------------------------------------------------
exports.updateCleaningTaskStatus = async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid task ID.",
      });
    }

    if (!["IN_PROGRESS"].includes(status)) {
      return res.status(400).json({
        success: false,
        message: "Cleaner can only change a task to IN_PROGRESS. Submit a sanitation report to complete it.",
      });
    }

    const task = await CleaningTask.findOne({
      _id: id,
      assignedTo: req.user.id,
      isActive: true,
    });

    if (!task) {
      return res.status(404).json({
        success: false,
        message: "Assigned cleaning task not found.",
      });
    }

    if (task.status !== "PENDING") {
      return res.status(400).json({
        success: false,
        message: "Only PENDING tasks can be started.",
      });
    }

    task.status = "IN_PROGRESS";
    await task.save();

    return res.status(200).json({
      success: true,
      message: "Cleaning task started successfully.",
      task,
    });
  } catch (error) {
    console.error("Update task status error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to update task status.",
    });
  }
};

// --------------------------------------------------
// 6. ARCHIVE TASK (FARM OWNER)
// DELETE /api/cleaning/tasks/:id
// --------------------------------------------------
exports.archiveCleaningTask = async (req, res) => {
  try {
    const { id } = req.params;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid task ID.",
      });
    }

    const task = await CleaningTask.findOne({
      _id: id,
      isActive: true,
    });

    if (!task) {
      return res.status(404).json({
        success: false,
        message: "Cleaning task not found.",
      });
    }

    if (task.status === "COMPLETED") {
      return res.status(400).json({
        success: false,
        message: "Completed tasks cannot be archived.",
      });
    }

    task.isActive = false;
    await task.save();

    return res.status(200).json({
      success: true,
      message: "Cleaning task archived successfully.",
    });
  } catch (error) {
    console.error("Archive cleaning task error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to archive cleaning task.",
    });
  }
};

// --------------------------------------------------
// 7. SUBMIT SANITATION REPORT (CLEANER)
// POST /api/cleaning/reports
// This also completes the task.
// --------------------------------------------------
exports.createSanitationReport = async (req, res) => {
  try {
    const {
      taskId,
      checklist,
      observations,
      notes,
    } = req.body;

    if (!taskId || !isValidId(taskId)) {
      return res.status(400).json({
        success: false,
        message: "A valid taskId is required.",
      });
    }

    if (!Array.isArray(checklist) || checklist.length === 0) {
      return res.status(400).json({
        success: false,
        message: "Please provide at least one checklist item.",
      });
    }

    const invalidItem = checklist.some(
      (item) =>
        !item ||
        typeof item.item !== "string" ||
        !item.item.trim() ||
        typeof item.completed !== "boolean"
    );

    if (invalidItem) {
      return res.status(400).json({
        success: false,
        message: "Each checklist item needs a name and completed true/false value.",
      });
    }

    const task = await CleaningTask.findOne({
      _id: taskId,
      assignedTo: req.user.id,
      isActive: true,
    });

    if (!task) {
      return res.status(404).json({
        success: false,
        message: "Assigned cleaning task not found.",
      });
    }

    if (task.status !== "IN_PROGRESS") {
      return res.status(400).json({
        success: false,
        message: "Start the task before submitting its sanitation report.",
      });
    }

    const existingReport = await SanitationReport.findOne({
      task: taskId,
    });

    if (existingReport) {
      return res.status(409).json({
        success: false,
        message: "A sanitation report already exists for this task.",
      });
    }

    const report = await SanitationReport.create({
      task: task._id,
      area: task.area,
      performedBy: req.user.id,
      checklist: checklist.map((item) => ({
        item: item.item.trim(),
        completed: item.completed,
      })),
      observations,
      notes,
    });

    task.status = "COMPLETED";
    task.completedAt = new Date();
    task.completionNotes = notes || observations || "";
    await task.save();

    const populatedReport = await SanitationReport.findById(report._id)
      .populate({
        path: "task",
        select: "title area status scheduledDate dueDate",
      })
      .populate("performedBy", "name email role");

    return res.status(201).json({
      success: true,
      message: "Sanitation report submitted and task completed successfully.",
      report: populatedReport,
    });
  } catch (error) {
    console.error("Create sanitation report error:", error);

    if (error.code === 11000) {
      return res.status(409).json({
        success: false,
        message: "A sanitation report already exists for this task.",
      });
    }

    return res.status(500).json({
      success: false,
      message: "Failed to submit sanitation report.",
    });
  }
};

// --------------------------------------------------
// 8. GET SANITATION REPORTS
// Owner: all reports
// Cleaner: own reports only
// GET /api/cleaning/reports
// --------------------------------------------------
exports.getSanitationReports = async (req, res) => {
  try {
    const { area, fromDate, toDate, page = 1, limit = 20 } = req.query;

    const filter = {};

    if (req.user.role === "CLEANER") {
      filter.performedBy = req.user.id;
    }

    if (area) {
      if (!AREAS.includes(area)) {
        return res.status(400).json({
          success: false,
          message: "Invalid cleaning area.",
        });
      }

      filter.area = area;
    }

    if (fromDate || toDate) {
      filter.reportDate = {};

      if (fromDate) {
        if (!isValidDate(fromDate)) {
          return res.status(400).json({
            success: false,
            message: "Invalid fromDate.",
          });
        }

        filter.reportDate.$gte = new Date(fromDate);
      }

      if (toDate) {
        if (!isValidDate(toDate)) {
          return res.status(400).json({
            success: false,
            message: "Invalid toDate.",
          });
        }

        filter.reportDate.$lte = new Date(toDate);
      }
    }

    const pageNumber = Math.max(parseInt(page, 10) || 1, 1);
    const pageLimit = Math.min(
      Math.max(parseInt(limit, 10) || 20, 1),
      100
    );

    const skip = (pageNumber - 1) * pageLimit;

    const [reports, total] = await Promise.all([
      SanitationReport.find(filter)
        .populate({
          path: "task",
          select: "title area status scheduledDate dueDate",
        })
        .populate("performedBy", "name email role")
        .sort({ reportDate: -1 })
        .skip(skip)
        .limit(pageLimit),

      SanitationReport.countDocuments(filter),
    ]);

    return res.status(200).json({
      success: true,
      total,
      page: pageNumber,
      pages: Math.ceil(total / pageLimit),
      reports,
    });
  } catch (error) {
    console.error("Get sanitation reports error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to retrieve sanitation reports.",
    });
  }
};

// --------------------------------------------------
// 9. GET DAILY CLEANING SUMMARY (FARM OWNER)
// GET /api/cleaning/summary
// --------------------------------------------------
exports.getCleaningSummary = async (req, res) => {
  try {
    const start = new Date();
    start.setHours(0, 0, 0, 0);

    const end = new Date(start);
    end.setDate(end.getDate() + 1);

    const [totalTasks, pending, inProgress, completed, overdue, reportsToday] =
      await Promise.all([
        CleaningTask.countDocuments({ isActive: true }),
        CleaningTask.countDocuments({
          isActive: true,
          status: "PENDING",
        }),
        CleaningTask.countDocuments({
          isActive: true,
          status: "IN_PROGRESS",
        }),
        CleaningTask.countDocuments({
          isActive: true,
          status: "COMPLETED",
        }),
        CleaningTask.countDocuments({
          isActive: true,
          status: { $ne: "COMPLETED" },
          dueDate: { $lt: new Date() },
        }),
        SanitationReport.countDocuments({
          reportDate: { $gte: start, $lt: end },
        }),
      ]);

    return res.status(200).json({
      success: true,
      summary: {
        totalTasks,
        pending,
        inProgress,
        completed,
        overdue,
        reportsToday,
      },
    });
  } catch (error) {
    console.error("Cleaning summary error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to generate cleaning summary.",
    });
  }
};
