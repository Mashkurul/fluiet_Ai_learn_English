
const express = require("express");
const router = express.Router();

const {
  getOwnerDashboard,
} = require("../controllers/dashboardController");

const {
  protect,
  authorize,
} = require("../middleware/authMiddleware");

router.get(
  "/owner",
  protect,
  authorize("FARM_OWNER"),
  getOwnerDashboard
);

module.exports = router;
