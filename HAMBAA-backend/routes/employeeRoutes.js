
const express = require("express");
const router = express.Router();

const {
  createEmployee,
  getEmployees,
  getEmployeeById,
  updateEmployee,
  resetEmployeePassword,
  updateEmployeeStatus,
} = require("../controllers/employeeController");

const { protect, authorize } = require("../middleware/authMiddleware");

// Every employee-management endpoint requires Owner access.
router.use(protect, authorize("FARM_OWNER"));

router.post("/", createEmployee);
router.get("/", getEmployees);
router.get("/:id", getEmployeeById);
router.put("/:id", updateEmployee);
router.patch("/:id/reset-password", resetEmployeePassword);
router.patch("/:id/status", updateEmployeeStatus);

module.exports = router;
