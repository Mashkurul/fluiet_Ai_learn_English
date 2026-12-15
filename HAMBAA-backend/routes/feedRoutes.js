
const express = require("express");
const router = express.Router();

const {
  createFeed,
  getFeeds,
  updateFeed,
  restockFeed,
  archiveFeed
} = require("../controllers/feedController");

const {
  protect,
  authorize
} = require("../middleware/authMiddleware");

router.use(protect);

// Owner and Cow Worker can view inventory
router.get(
  "/",
  authorize("FARM_OWNER", "COW_WORKER"),
  getFeeds
);

// Owner-only operations
router.post(
  "/",
  authorize("FARM_OWNER"),
  createFeed
);

router.put(
  "/:id",
  authorize("FARM_OWNER"),
  updateFeed
);

router.patch(
  "/:id/restock",
  authorize("FARM_OWNER"),
  restockFeed
);

router.delete(
  "/:id",
  authorize("FARM_OWNER"),
  archiveFeed
);

module.exports = router;
