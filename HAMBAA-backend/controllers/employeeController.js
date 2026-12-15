
const bcrypt = require("bcryptjs");
const User = require("../models/User");

const STAFF_ROLES = [
  "COW_WORKER",
  "CLEANER",
  "WATCHMAN",
  "SALESMAN",
];

const isValidEmail = (email) =>
  /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);

// ============================================
// 1. CREATE EMPLOYEE
// POST /api/employees
// ============================================
exports.createEmployee = async (req, res) => {
  try {
    const { name, email, password, role, employeeId } = req.body;

    if (!name || !email || !password || !role) {
      return res.status(400).json({
        success: false,
        message: "Name, email, password and role are required.",
      });
    }

    if (!isValidEmail(email)) {
      return res.status(400).json({
        success: false,
        message: "Please provide a valid email address.",
      });
    }

    if (password.length < 8) {
      return res.status(400).json({
        success: false,
        message: "Password must contain at least 8 characters.",
      });
    }

    if (!STAFF_ROLES.includes(role)) {
      return res.status(400).json({
        success: false,
        message: "Invalid employee role.",
      });
    }

    const normalizedEmail = email.trim().toLowerCase();
    const normalizedEmployeeId = employeeId
      ? employeeId.trim().toUpperCase()
      : undefined;

    const existingUser = await User.findOne({
      email: normalizedEmail,
    });

    if (existingUser) {
      return res.status(409).json({
        success: false,
        message: "An account with this email already exists.",
      });
    }

    if (normalizedEmployeeId) {
      const existingEmployeeId = await User.findOne({
        employeeId: normalizedEmployeeId,
      });

      if (existingEmployeeId) {
        return res.status(409).json({
          success: false,
          message: "This employee ID is already in use.",
        });
      }
    }

    const hashedPassword = await bcrypt.hash(password, 10);

    const employee = await User.create({
      name: name.trim(),
      email: normalizedEmail,
      password: hashedPassword,
      role,
      employeeId: normalizedEmployeeId,
      isActive: true,
    });

    return res.status(201).json({
      success: true,
      message: "Employee registered successfully.",
      employee: {
        _id: employee._id,
        name: employee.name,
        email: employee.email,
        role: employee.role,
        employeeId: employee.employeeId,
        isActive: employee.isActive,
        createdAt: employee.createdAt,
      },
    });
  } catch (error) {
    console.error("Create employee error:", error);

    if (error.code === 11000) {
      return res.status(409).json({
        success: false,
        message: "Email or employee ID already exists.",
      });
    }

    return res.status(500).json({
      success: false,
      message: "Failed to register employee.",
    });
  }
};

// ============================================
// 2. GET ALL EMPLOYEES
// GET /api/employees
// ============================================
exports.getEmployees = async (req, res) => {
  try {
    const filter = {
      role: { $in: STAFF_ROLES },
    };

    if (req.query.role) {
      if (!STAFF_ROLES.includes(req.query.role)) {
        return res.status(400).json({
          success: false,
          message: "Invalid employee role filter.",
        });
      }

      filter.role = req.query.role;
    }

    if (req.query.status === "active") {
      filter.isActive = true;
    } else if (req.query.status === "inactive") {
      filter.isActive = false;
    }

    if (req.query.search) {
      const search = req.query.search.trim().replace(
        /[.*+?^${}()|[\]\\]/g,
        "\\$&"
      );

      filter.$or = [
        { name: { $regex: search, $options: "i" } },
        { email: { $regex: search, $options: "i" } },
        { employeeId: { $regex: search, $options: "i" } },
      ];
    }

    const page = Math.max(parseInt(req.query.page, 10) || 1, 1);
    const limit = Math.min(
      Math.max(parseInt(req.query.limit, 10) || 20, 1),
      100
    );
    const skip = (page - 1) * limit;

    const [employees, total] = await Promise.all([
      User.find(filter)
        .select("-password")
        .sort({ createdAt: -1 })
        .skip(skip)
        .limit(limit),

      User.countDocuments(filter),
    ]);

    return res.status(200).json({
      success: true,
      total,
      page,
      pages: Math.ceil(total / limit),
      employees,
    });
  } catch (error) {
    console.error("Get employees error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to retrieve employees.",
    });
  }
};

// ============================================
// 3. GET EMPLOYEE BY ID
// GET /api/employees/:id
// ============================================
exports.getEmployeeById = async (req, res) => {
  try {
    const { id } = req.params;

    if (!/^[a-f\d]{24}$/i.test(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid employee ID.",
      });
    }

    const employee = await User.findOne({
      _id: id,
      role: { $in: STAFF_ROLES },
    }).select("-password");

    if (!employee) {
      return res.status(404).json({
        success: false,
        message: "Employee not found.",
      });
    }

    return res.status(200).json({
      success: true,
      employee,
    });
  } catch (error) {
    console.error("Get employee error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to retrieve employee.",
    });
  }
};

// ============================================
// 4. UPDATE EMPLOYEE
// PUT /api/employees/:id
// ============================================
exports.updateEmployee = async (req, res) => {
  try {
    const { id } = req.params;

    if (!/^[a-f\d]{24}$/i.test(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid employee ID.",
      });
    }

    const employee = await User.findOne({
      _id: id,
      role: { $in: STAFF_ROLES },
    });

    if (!employee) {
      return res.status(404).json({
        success: false,
        message: "Employee not found.",
      });
    }

    const { name, email, employeeId, role } = req.body;

    if (name !== undefined) {
      if (!String(name).trim()) {
        return res.status(400).json({
          success: false,
          message: "Name cannot be empty.",
        });
      }

      employee.name = String(name).trim();
    }

    if (email !== undefined) {
      const normalizedEmail = String(email).trim().toLowerCase();

      if (!isValidEmail(normalizedEmail)) {
        return res.status(400).json({
          success: false,
          message: "Please provide a valid email.",
        });
      }

      const duplicateEmail = await User.findOne({
        email: normalizedEmail,
        _id: { $ne: id },
      });

      if (duplicateEmail) {
        return res.status(409).json({
          success: false,
          message: "This email is already in use.",
        });
      }

      employee.email = normalizedEmail;
    }

    if (employeeId !== undefined) {
      const normalizedEmployeeId = employeeId
        ? String(employeeId).trim().toUpperCase()
        : "";

      if (normalizedEmployeeId) {
        const duplicateId = await User.findOne({
          employeeId: normalizedEmployeeId,
          _id: { $ne: id },
        });

        if (duplicateId) {
          return res.status(409).json({
            success: false,
            message: "This employee ID is already in use.",
          });
        }
      }

      employee.employeeId = normalizedEmployeeId || undefined;
    }

    if (role !== undefined) {
      if (!STAFF_ROLES.includes(role)) {
        return res.status(400).json({
          success: false,
          message: "Invalid employee role.",
        });
      }

      employee.role = role;
    }

    await employee.save();

    return res.status(200).json({
      success: true,
      message: "Employee updated successfully.",
      employee: {
        _id: employee._id,
        name: employee.name,
        email: employee.email,
        role: employee.role,
        employeeId: employee.employeeId,
        isActive: employee.isActive,
      },
    });
  } catch (error) {
    console.error("Update employee error:", error);

    if (error.code === 11000) {
      return res.status(409).json({
        success: false,
        message: "Email or employee ID already exists.",
      });
    }

    return res.status(500).json({
      success: false,
      message: "Failed to update employee.",
    });
  }
};

// ============================================
// 5. RESET EMPLOYEE PASSWORD
// PATCH /api/employees/:id/reset-password
// ============================================
exports.resetEmployeePassword = async (req, res) => {
  try {
    const { id } = req.params;
    const { newPassword } = req.body;

    if (!/^[a-f\d]{24}$/i.test(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid employee ID.",
      });
    }

    if (!newPassword || newPassword.length < 8) {
      return res.status(400).json({
        success: false,
        message: "New password must contain at least 8 characters.",
      });
    }

    const employee = await User.findOne({
      _id: id,
      role: { $in: STAFF_ROLES },
    });

    if (!employee) {
      return res.status(404).json({
        success: false,
        message: "Employee not found.",
      });
    }

    employee.password = await bcrypt.hash(newPassword, 10);
    await employee.save();

    return res.status(200).json({
      success: true,
      message: "Employee password reset successfully.",
    });
  } catch (error) {
    console.error("Reset employee password error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to reset employee password.",
    });
  }
};

// ============================================
// 6. ACTIVATE / DEACTIVATE EMPLOYEE
// PATCH /api/employees/:id/status
// ============================================
exports.updateEmployeeStatus = async (req, res) => {
  try {
    const { id } = req.params;
    const { isActive } = req.body;

    if (!/^[a-f\d]{24}$/i.test(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid employee ID.",
      });
    }

    if (typeof isActive !== "boolean") {
      return res.status(400).json({
        success: false,
        message: "isActive must be true or false.",
      });
    }

    const employee = await User.findOne({
      _id: id,
      role: { $in: STAFF_ROLES },
    });

    if (!employee) {
      return res.status(404).json({
        success: false,
        message: "Employee not found.",
      });
    }

    employee.isActive = isActive;
    await employee.save();

    return res.status(200).json({
      success: true,
      message: isActive
        ? "Employee account activated successfully."
        : "Employee account deactivated successfully.",
      employee: {
        _id: employee._id,
        name: employee.name,
        email: employee.email,
        role: employee.role,
        isActive: employee.isActive,
      },
    });
  } catch (error) {
    console.error("Update employee status error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to update employee status.",
    });
  }
};
