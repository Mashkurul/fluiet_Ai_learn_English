
const express = require("express");
const router = express.Router();

const {
  createCleaningTask,
  getCleaningTasks,
  getCleaningTaskById,
  updateCleaningTask,
  updateCleaningTaskStatus,
  archiveCleaningTask,
  createSanitationReport,
  getSanitationReports,
  getCleaningSummary,
} = require("../controllers/cleaningController");

const { protect, authorize } = require("../middleware/authMiddleware");

// All cleaning routes require login.
router.use(protect);

// Owner dashboard summary
router.get(
  "/summary",
  authorize("FARM_OWNER"),
  getCleaningSummary
);

// Cleaning tasks
router.post(
  "/tasks",
  authorize("FARM_OWNER"),
  createCleaningTask
);

router.get(
  "/tasks",
  authorize("FARM_OWNER", "CLEANER"),
  getCleaningTasks
);

router.get(
  "/tasks/:id",
  authorize("FARM_OWNER", "CLEANER"),
  getCleaningTaskById
);

router.put(
  "/tasks/:id",
  authorize("FARM_OWNER"),
  updateCleaningTask
);

router.patch(
  "/tasks/:id/status",
  authorize("CLEANER"),
  updateCleaningTaskStatus
);

router.delete(
  "/tasks/:id",
  authorize("FARM_OWNER"),
  archiveCleaningTask
);

// Sanitation reports
router.post(
  "/reports",
  authorize("CLEANER"),
  createSanitationReport
);

router.get(
  "/reports",
  authorize("FARM_OWNER", "CLEANER"),
  getSanitationReports
);

module.exports = router;
