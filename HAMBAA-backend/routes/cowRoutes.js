
const express = require("express");
const router = express.Router();

const {
  createCow,
  getCows,
  getCowById,
  updateCow,
  archiveCow
} = require("../controllers/cowController");

const {
  protect,
  authorize
} = require("../middleware/authMiddleware");

router.use(protect);

// Owner and Cow Worker can view cows
router.get(
  "/",
  authorize("FARM_OWNER", "COW_WORKER"),
  getCows
);

router.get(
  "/:id",
  authorize("FARM_OWNER", "COW_WORKER"),
  getCowById
);

// Only Farm Owner can manage cow records
router.post(
  "/",
  authorize("FARM_OWNER"),
  createCow
);

router.put(
  "/:id",
  authorize("FARM_OWNER"),
  updateCow
);

router.delete(
  "/:id",
  authorize("FARM_OWNER"),
  archiveCow
);

module.exports = router;
