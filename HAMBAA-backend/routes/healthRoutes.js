
const express = require("express");
const router = express.Router();

const {
  createHealthIssue,
  getHealthIssues,
  reviewHealthIssue,
  createHealthRecord,
  getHealthRecords,
  getHealthRecordById
} = require("../controllers/healthController");

const {
  protect,
  authorize
} = require("../middleware/authMiddleware");

router.use(protect);

// Health issue reporting: owner and worker
router.post(
  "/issues",
  authorize("FARM_OWNER", "COW_WORKER"),
  createHealthIssue
);

router.get(
  "/issues",
  authorize("FARM_OWNER", "COW_WORKER"),
  getHealthIssues
);

// Review issue: owner only
router.patch(
  "/issues/:id/review",
  authorize("FARM_OWNER"),
  reviewHealthIssue
);

// Health records: owner creates, owner and worker view
router.post(
  "/records",
  authorize("FARM_OWNER"),
  createHealthRecord
);

router.get(
  "/records",
  authorize("FARM_OWNER", "COW_WORKER"),
  getHealthRecords
);

router.get(
  "/records/:id",
  authorize("FARM_OWNER", "COW_WORKER"),
  getHealthRecordById
);

module.exports = router;
