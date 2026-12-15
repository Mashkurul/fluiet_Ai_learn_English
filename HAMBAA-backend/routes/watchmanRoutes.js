
const express = require("express");
const router = express.Router();

const {
  createVisitorEntry,
  getVisitors,
  exitVisitor,

  createVehicleEntry,
  getVehicles,
  exitVehicle,

  createDelivery,
  getDeliveries,

  createIncident,
  getIncidents,
  reviewIncident,

  checkIn,
  checkOut,
  getAttendance,

  getWatchmanSummary,
} = require("../controllers/watchmanController");

const { protect, authorize } = require("../middleware/authMiddleware");

// All routes require authentication.
router.use(protect);

// ------------------------------
// OWNER DASHBOARD
// ------------------------------
router.get(
  "/summary",
  authorize("FARM_OWNER"),
  getWatchmanSummary
);

// ------------------------------
// VISITOR MANAGEMENT
// ------------------------------
router.post(
  "/visitors",
  authorize("WATCHMAN"),
  createVisitorEntry
);

router.get(
  "/visitors",
  authorize("FARM_OWNER", "WATCHMAN"),
  getVisitors
);

router.patch(
  "/visitors/:id/exit",
  authorize("WATCHMAN"),
  exitVisitor
);

// ------------------------------
// VEHICLE MANAGEMENT
// ------------------------------
router.post(
  "/vehicles",
  authorize("WATCHMAN"),
  createVehicleEntry
);

router.get(
  "/vehicles",
  authorize("FARM_OWNER", "WATCHMAN"),
  getVehicles
);

router.patch(
  "/vehicles/:id/exit",
  authorize("WATCHMAN"),
  exitVehicle
);

// ------------------------------
// DELIVERY MANAGEMENT
// ------------------------------
router.post(
  "/deliveries",
  authorize("WATCHMAN"),
  createDelivery
);

router.get(
  "/deliveries",
  authorize("FARM_OWNER", "WATCHMAN"),
  getDeliveries
);

// ------------------------------
// SECURITY INCIDENTS
// ------------------------------
router.post(
  "/incidents",
  authorize("WATCHMAN"),
  createIncident
);

router.get(
  "/incidents",
  authorize("FARM_OWNER", "WATCHMAN"),
  getIncidents
);

router.patch(
  "/incidents/:id/review",
  authorize("FARM_OWNER"),
  reviewIncident
);

// ------------------------------
// WATCHMAN ATTENDANCE
// ------------------------------
router.post(
  "/attendance/check-in",
  authorize("WATCHMAN"),
  checkIn
);

router.patch(
  "/attendance/check-out",
  authorize("WATCHMAN"),
  checkOut
);

router.get(
  "/attendance",
  authorize("FARM_OWNER", "WATCHMAN"),
  getAttendance
);

module.exports = router;
