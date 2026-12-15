
const express = require("express");
const router = express.Router();

const {
  getOwnerDashboard,
  getWorkerDashboard,
  getCleanerDashboard,
  getWatchmanDashboard,
  getSalesmanDashboard,
} = require("../controllers/dashboardController");

const {
  protect,
  authorize,
} = require("../middleware/authMiddleware");

// Farm Owner
router.get(
  "/owner",
  protect,
  authorize("FARM_OWNER"),
  getOwnerDashboard
);

// Cow Worker
router.get(
  "/worker",
  protect,
  authorize("COW_WORKER"),
  getWorkerDashboard
);

// Cleaner
router.get(
  "/cleaner",
  protect,
  authorize("CLEANER"),
  getCleanerDashboard
);

// Watchman
router.get(
  "/watchman",
  protect,
  authorize("WATCHMAN"),
  getWatchmanDashboard
);

// Salesman
router.get(
  "/salesman",
  protect,
  authorize("SALESMAN"),
  getSalesmanDashboard
);

module.exports = router;
