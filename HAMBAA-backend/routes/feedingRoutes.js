
const express = require("express");
const router = express.Router();

const {
  createFeedingRecord,
  getFeedingRecords,
  getFeedingRecordById,
  getDailyFeedingSummary
} = require("../controllers/feedingController");

const {
  protect,
  authorize
} = require("../middleware/authMiddleware");

router.use(protect);

// Daily summary must be before /:id
router.get(
  "/summary/daily",
  authorize("FARM_OWNER"),
  getDailyFeedingSummary
);

// Owner and Cow Worker
router.get(
  "/",
  authorize("FARM_OWNER", "COW_WORKER"),
  getFeedingRecords
);

router.post(
  "/",
  authorize("FARM_OWNER", "COW_WORKER"),
  createFeedingRecord
);

router.get(
  "/:id",
  authorize("FARM_OWNER", "COW_WORKER"),
  getFeedingRecordById
);

module.exports = router;
