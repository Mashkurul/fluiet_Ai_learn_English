
const User = require("../models/User");
const Cow = require("../models/Cow");
const MilkRecord = require("../models/MilkRecord");
const Feed = require("../models/Feed");
const HealthIssue = require("../models/HealthIssue");
const CleaningTask = require("../models/CleaningTask");
const SanitationReport = require("../models/SanitationReport");
const VisitorLog = require("../models/VisitorLog");
const VehicleLog = require("../models/VehicleLog");
const DeliveryLog = require("../models/DeliveryLog");
const SecurityIncident = require("../models/SecurityIncident");
const WatchmanAttendance = require("../models/WatchmanAttendance");
const Product = require("../models/Product");
const Sale = require("../models/Sale");
const mongoose = require("mongoose");
const FeedingRecord = require("../models/FeedingRecord");
const Customer = require("../models/Customer");

const STAFF_ROLES = [
  "COW_WORKER",
  "CLEANER",
  "WATCHMAN",
  "SALESMAN",
];

// GET /api/dashboard/worker
exports.getWorkerDashboard = async (req, res) => {
  try {
    const workerId = new mongoose.Types.ObjectId(req.user.id);

    const {
      start: todayStart,
      end: todayEnd,
      dateString,
    } = getBangladeshDateRange();

    const todayRange = {
      $gte: todayStart,
      $lt: todayEnd,
    };

    // Find this worker's active assigned cows.
    const assignedCows = await Cow.find({
      assignedWorker: workerId,
      isActive: true,
    })
      .select("tagId name breed gender status weightKg")
      .sort({ name: 1 })
      .lean();

    const assignedCowIds = assignedCows.map((cow) => cow._id);

    const [
      healthyCows,
      cowsUnderTreatment,
      quarantinedCows,

      milkToday,
      feedingRecordsToday,

      totalIssuesReported,
      openIssuesReported,
      emergencyIssuesReported,
      healthIssuesToday,
      recentHealthIssues,
    ] = await Promise.all([
      // Assigned cow health statistics
      Cow.countDocuments({
        assignedWorker: workerId,
        isActive: true,
        status: "HEALTHY",
      }),

      Cow.countDocuments({
        assignedWorker: workerId,
        isActive: true,
        status: "UNDER_TREATMENT",
      }),

      Cow.countDocuments({
        assignedWorker: workerId,
        isActive: true,
        status: "QUARANTINED",
      }),

      // Milk recorded by this worker today
      MilkRecord.aggregate([
        {
          $match: {
            recordedBy: workerId,
            date: todayRange,
          },
        },
        {
          $group: {
            _id: "$session",
            totalLiters: {
              $sum: "$quantityLiters",
            },
            recordCount: {
              $sum: 1,
            },
          },
        },
      ]),

      // Feeding records entered by this worker today
      FeedingRecord.countDocuments({
        recordedBy: workerId,
        date: todayRange,
      }),

      // Health issues reported by this worker
      HealthIssue.countDocuments({
        reportedBy: workerId,
      }),

      HealthIssue.countDocuments({
        reportedBy: workerId,
        status: { $in: ["REPORTED", "UNDER_REVIEW"] },
      }),

      HealthIssue.countDocuments({
        reportedBy: workerId,
        severity: "EMERGENCY",
        status: { $ne: "RESOLVED" },
      }),

      HealthIssue.countDocuments({
        reportedBy: workerId,
        observedAt: todayRange,
      }),

      HealthIssue.find({
        reportedBy: workerId,
      })
        .populate("cow", "tagId name status")
        .sort({ observedAt: -1 })
        .limit(5)
        .lean(),
    ]);

    const morningMilk =
      milkToday.find((item) => item._id === "MORNING") || {
        totalLiters: 0,
        recordCount: 0,
      };

    const eveningMilk =
      milkToday.find((item) => item._id === "EVENING") || {
        totalLiters: 0,
        recordCount: 0,
      };

    return res.status(200).json({
      success: true,
      date: dateString,

      dashboard: {
        overview: {
          assignedCows: assignedCows.length,
          healthyCows,
          cowsUnderTreatment,
          quarantinedCows,
        },

        milkToday: {
          morningLiters: morningMilk.totalLiters,
          eveningLiters: eveningMilk.totalLiters,
          totalLiters:
            morningMilk.totalLiters + eveningMilk.totalLiters,
          recordCount:
            morningMilk.recordCount + eveningMilk.recordCount,
        },

        feedingToday: {
          recordCount: feedingRecordsToday,
        },

        health: {
          totalIssuesReported,
          openIssuesReported,
          emergencyIssuesReported,
          reportsToday: healthIssuesToday,
        },

        assignedCowList: assignedCows,

        recentHealthIssues,
      },
    });
  } catch (error) {
    console.error("Worker dashboard error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to load worker dashboard",
      error: error.message,
    });
  }
};

// GET /api/dashboard/cleaner
exports.getCleanerDashboard = async (req, res) => {
  try {
    const cleanerId = req.user.id;

    const {
      start: todayStart,
      end: todayEnd,
      dateString,
    } = getBangladeshDateRange();

    const todayRange = {
      $gte: todayStart,
      $lt: todayEnd,
    };

    const activeTaskFilter = {
      assignedTo: cleanerId,
      isActive: true,
    };

    const [
      totalAssignedTasks,
      pendingTasks,
      inProgressTasks,
      completedTasks,
      tasksToday,
      overdueTasks,
      reportsToday,
      totalReports,
      assignedTaskList,
      recentReports,
    ] = await Promise.all([
      // Total active tasks assigned to this cleaner
      CleaningTask.countDocuments(activeTaskFilter),

      // Pending tasks
      CleaningTask.countDocuments({
        ...activeTaskFilter,
        status: "PENDING",
      }),

      // Tasks in progress
      CleaningTask.countDocuments({
        ...activeTaskFilter,
        status: "IN_PROGRESS",
      }),

      // Completed tasks
      CleaningTask.countDocuments({
        ...activeTaskFilter,
        status: "COMPLETED",
      }),

      // Tasks scheduled today
      CleaningTask.countDocuments({
        ...activeTaskFilter,
        scheduledDate: todayRange,
      }),

      // Overdue tasks that are not completed
      CleaningTask.countDocuments({
        ...activeTaskFilter,
        status: { $in: ["PENDING", "IN_PROGRESS"] },
        dueDate: { $lt: todayStart },
      }),

      // Sanitation reports submitted today
      SanitationReport.countDocuments({
        performedBy: cleanerId,
        reportDate: todayRange,
      }),

      // Total reports submitted by this cleaner
      SanitationReport.countDocuments({
        performedBy: cleanerId,
      }),

      // Assigned task list
      CleaningTask.find(activeTaskFilter)
        .select(
          "title description area scheduledDate dueDate priority status completionNotes completedAt"
        )
        .sort({ scheduledDate: 1 })
        .limit(20)
        .lean(),

      // Recent sanitation reports
      SanitationReport.find({
        performedBy: cleanerId,
      })
        .populate("task", "title area status")
        .sort({ reportDate: -1 })
        .limit(5)
        .lean(),
    ]);

    return res.status(200).json({
      success: true,
      date: dateString,

      dashboard: {
        overview: {
          totalAssignedTasks,
          pendingTasks,
          inProgressTasks,
          completedTasks,
          tasksToday,
          overdueTasks,
        },

        sanitation: {
          reportsToday,
          totalReports,
        },

        assignedTaskList,

        recentReports,
      },
    });
  } catch (error) {
    console.error("Cleaner dashboard error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to load cleaner dashboard",
      error: error.message,
    });
  }
};

// GET /api/dashboard/watchman
exports.getWatchmanDashboard = async (req, res) => {
  try {
    const watchmanId = req.user.id;

    const {
      start: todayStart,
      end: todayEnd,
      dateString,
    } = getBangladeshDateRange();

    const todayRange = {
      $gte: todayStart,
      $lt: todayEnd,
    };

    const [
      visitorsToday,
      activeVisitors,

      vehiclesToday,
      activeVehicles,

      deliveriesToday,

      incidentsToday,
      unresolvedIncidents,

      attendanceToday,

      recentVisitors,
      recentVehicles,
      recentDeliveries,
      recentIncidents,
    ] = await Promise.all([
      // Visitors recorded by this Watchman today
      VisitorLog.countDocuments({
        recordedBy: watchmanId,
        entryAt: todayRange,
      }),

      // Visitors who have not exited yet
      VisitorLog.countDocuments({
        recordedBy: watchmanId,
        exitAt: null,
      }),

      // Vehicles recorded by this Watchman today
      VehicleLog.countDocuments({
        recordedBy: watchmanId,
        entryAt: todayRange,
      }),

      // Vehicles that have not exited yet
      VehicleLog.countDocuments({
        recordedBy: watchmanId,
        exitAt: null,
      }),

      // Deliveries received today
      DeliveryLog.countDocuments({
        recordedBy: watchmanId,
        deliveryAt: todayRange,
      }),

      // Incidents reported today
      SecurityIncident.countDocuments({
        reportedBy: watchmanId,
        occurredAt: todayRange,
      }),

      // Unresolved incidents reported by this Watchman
      SecurityIncident.countDocuments({
        reportedBy: watchmanId,
        status: { $ne: "RESOLVED" },
      }),

      // Today's attendance record
      WatchmanAttendance.findOne({
        watchman: watchmanId,
        date: todayRange,
      })
        .sort({ checkIn: -1 })
        .lean(),

      // Recent visitor records
      VisitorLog.find({
        recordedBy: watchmanId,
      })
        .sort({ entryAt: -1 })
        .limit(5)
        .lean(),

      // Recent vehicle records
      VehicleLog.find({
        recordedBy: watchmanId,
      })
        .sort({ entryAt: -1 })
        .limit(5)
        .lean(),

      // Recent delivery records
      DeliveryLog.find({
        recordedBy: watchmanId,
      })
        .sort({ deliveryAt: -1 })
        .limit(5)
        .lean(),

      // Recent security incidents
      SecurityIncident.find({
        reportedBy: watchmanId,
      })
        .sort({ occurredAt: -1 })
        .limit(5)
        .lean(),
    ]);

    return res.status(200).json({
      success: true,
      date: dateString,

      dashboard: {
        visitors: {
          visitorsToday,
          activeVisitors,
        },

        vehicles: {
          vehiclesToday,
          activeVehicles,
        },

        deliveries: {
          deliveriesToday,
        },

        security: {
          incidentsToday,
          unresolvedIncidents,
        },

        attendance: {
          checkedIn: Boolean(
            attendanceToday && !attendanceToday.checkOut
          ),
          checkIn: attendanceToday
            ? attendanceToday.checkIn
            : null,
          checkOut: attendanceToday
            ? attendanceToday.checkOut
            : null,
        },

        recentActivity: {
          visitors: recentVisitors,
          vehicles: recentVehicles,
          deliveries: recentDeliveries,
          incidents: recentIncidents,
        },
      },
    });
  } catch (error) {
    console.error("Watchman dashboard error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to load watchman dashboard",
      error: error.message,
    });
  }
};

// GET /api/dashboard/salesman
exports.getSalesmanDashboard = async (req, res) => {
  try {
    const salesmanId = req.user.id;
    const salesmanObjectId = new mongoose.Types.ObjectId(salesmanId);

    const {
      start: todayStart,
      end: todayEnd,
      dateString,
    } = getBangladeshDateRange();

    const {
      start: monthStart,
      end: monthEnd,
    } = getBangladeshMonthRange();

    // Only this salesman's sales
    const todayFilter = {
      soldBy: salesmanObjectId,
      soldAt: {
        $gte: todayStart,
        $lt: todayEnd,
      },
    };

    const monthFilter = {
      soldBy: salesmanObjectId,
      soldAt: {
        $gte: monthStart,
        $lt: monthEnd,
      },
    };

    const [
      salesTodayResult,
      salesMonthResult,
      totalCustomers,
      totalProducts,
      lowStockProducts,
      lowStockProductItems,
      recentSales,
    ] = await Promise.all([
      // Today's sales
      Sale.aggregate([
        { $match: todayFilter },
        {
          $group: {
            _id: null,
            saleCount: { $sum: 1 },
            totalSales: { $sum: "$totalAmount" },
            collectedAmount: { $sum: "$paidAmount" },
            dueAmount: { $sum: "$dueAmount" },
          },
        },
      ]),

      // This month's sales
      Sale.aggregate([
        { $match: monthFilter },
        {
          $group: {
            _id: null,
            saleCount: { $sum: 1 },
            totalSales: { $sum: "$totalAmount" },
            collectedAmount: { $sum: "$paidAmount" },
            dueAmount: { $sum: "$dueAmount" },
          },
        },
      ]),

      // Active farm customers
      Customer.countDocuments({ isActive: true }),

      // Active products
      Product.countDocuments({ isActive: true }),

      // Low-stock product count
      Product.countDocuments({
        isActive: true,
        $expr: {
          $lte: ["$stockQuantity", "$lowStockThreshold"],
        },
      }),

      // First five low-stock products
      Product.find({
        isActive: true,
        $expr: {
          $lte: ["$stockQuantity", "$lowStockThreshold"],
        },
      })
        .select("name sku category unit stockQuantity lowStockThreshold")
        .limit(5)
        .lean(),

      // Latest five sales made by this salesman
      Sale.find({ soldBy: salesmanId })
        .select(
          "receiptNumber customerName customerPhone items subtotal discount totalAmount paidAmount dueAmount paymentStatus paymentMethod soldAt"
        )
        .sort({ soldAt: -1 })
        .limit(5)
        .lean(),
    ]);

    const emptySummary = {
      saleCount: 0,
      totalSales: 0,
      collectedAmount: 0,
      dueAmount: 0,
    };

    const salesToday = salesTodayResult[0] || emptySummary;
    const salesThisMonth = salesMonthResult[0] || emptySummary;

    return res.status(200).json({
      success: true,
      date: dateString,

      dashboard: {
        overview: {
          totalCustomers,
          totalProducts,
          lowStockProducts,
        },

        salesToday: {
          saleCount: salesToday.saleCount,
          totalSales: salesToday.totalSales,
          collectedAmount: salesToday.collectedAmount,
          dueAmount: salesToday.dueAmount,
        },

        salesThisMonth: {
          saleCount: salesThisMonth.saleCount,
          totalSales: salesThisMonth.totalSales,
          collectedAmount: salesThisMonth.collectedAmount,
          dueAmount: salesThisMonth.dueAmount,
        },

        inventory: {
          lowStockProducts: lowStockProductItems,
        },

        recentSales,
      },
    });
  } catch (error) {
    console.error("Salesman dashboard error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to load salesman dashboard",
      error: error.message,
    });
  }
};


// Get today's date boundaries using Bangladesh time (UTC+6).
const getBangladeshDateRange = () => {
  const now = new Date();

  const dateString = new Intl.DateTimeFormat("en-CA", {
    timeZone: "Asia/Dhaka",
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
  }).format(now);

  const start = new Date(`${dateString}T00:00:00+06:00`);
  const end = new Date(start.getTime() + 24 * 60 * 60 * 1000);

  return { start, end, dateString };
};

const getBangladeshMonthRange = () => {
  const { dateString } = getBangladeshDateRange();
  const [year, month] = dateString.split("-").map(Number);

  const start = new Date(
    `${year}-${String(month).padStart(2, "0")}-01T00:00:00+06:00`
  );

  const nextMonthYear = month === 12 ? year + 1 : year;
  const nextMonth = month === 12 ? 1 : month + 1;

  const end = new Date(
    `${nextMonthYear}-${String(nextMonth).padStart(2, "0")}-01T00:00:00+06:00`
  );

  return { start, end };
};

const getSalesSummary = async (start, end) => {
  const result = await Sale.aggregate([
    {
      $match: {
        soldAt: { $gte: start, $lt: end },
      },
    },
    {
      $group: {
        _id: null,
        saleCount: { $sum: 1 },
        totalSales: { $sum: "$totalAmount" },
        collectedAmount: { $sum: "$paidAmount" },
        dueAmount: { $sum: "$dueAmount" },
      },
    },
  ]);

  return (
    result[0] || {
      saleCount: 0,
      totalSales: 0,
      collectedAmount: 0,
      dueAmount: 0,
    }
  );
};

// GET /api/dashboard/owner
exports.getOwnerDashboard = async (req, res) => {
  try {
    const { start: todayStart, end: todayEnd, dateString } =
      getBangladeshDateRange();

    const { start: monthStart, end: monthEnd } =
      getBangladeshMonthRange();

    const todayRange = {
      $gte: todayStart,
      $lt: todayEnd,
    };

    const [
      totalCows,
      healthyCows,
      cowsUnderTreatment,
      quarantinedCows,

      totalEmployees,
      activeEmployees,
      inactiveEmployees,

      milkToday,
      salesToday,
      salesThisMonth,

      totalFeeds,
      lowStockFeeds,
      totalProducts,
      lowStockProducts,

      openHealthIssues,
      emergencyHealthIssues,

      pendingCleaningTasks,
      inProgressCleaningTasks,
      completedCleaningTasks,
      sanitationReportsToday,

      visitorsToday,
      vehiclesToday,
      deliveriesToday,
      incidentsToday,
      watchmenOnDutyToday,
    ] = await Promise.all([
      // Cow overview
      Cow.countDocuments({ isActive: true }),
      Cow.countDocuments({ isActive: true, status: "HEALTHY" }),
      Cow.countDocuments({
        isActive: true,
        status: "UNDER_TREATMENT",
      }),
      Cow.countDocuments({
        isActive: true,
        status: "QUARANTINED",
      }),

      // Employee overview
      User.countDocuments({ role: { $in: STAFF_ROLES } }),
      User.countDocuments({
        role: { $in: STAFF_ROLES },
        isActive: true,
      }),
      User.countDocuments({
        role: { $in: STAFF_ROLES },
        isActive: false,
      }),

      // Milk production today
      MilkRecord.aggregate([
        { $match: { date: todayRange } },
        {
          $group: {
            _id: "$session",
            totalLiters: { $sum: "$quantityLiters" },
            recordCount: { $sum: 1 },
          },
        },
      ]),

      // Sales today and this month
      getSalesSummary(todayStart, todayEnd),
      getSalesSummary(monthStart, monthEnd),

      // Feed inventory
      Feed.countDocuments({ isActive: true }),
      Feed.countDocuments({
        isActive: true,
        $expr: { $lte: ["$stockQuantity", "$lowStockThreshold"] },
      }),

      // Product inventory
      Product.countDocuments({ isActive: true }),
      Product.countDocuments({
        isActive: true,
        $expr: { $lte: ["$stockQuantity", "$lowStockThreshold"] },
      }),

      // Health overview
      HealthIssue.countDocuments({
        status: { $in: ["REPORTED", "UNDER_REVIEW"] },
      }),
      HealthIssue.countDocuments({
        severity: "EMERGENCY",
        status: { $ne: "RESOLVED" },
      }),

      // Cleaning overview
      CleaningTask.countDocuments({
        isActive: true,
        status: "PENDING",
      }),
      CleaningTask.countDocuments({
        isActive: true,
        status: "IN_PROGRESS",
      }),
      CleaningTask.countDocuments({
        isActive: true,
        status: "COMPLETED",
      }),
      SanitationReport.countDocuments({
        reportDate: todayRange,
      }),

      // Watchman and security activity today
      VisitorLog.countDocuments({ createdAt: todayRange }),
      VehicleLog.countDocuments({ createdAt: todayRange }),
      DeliveryLog.countDocuments({ createdAt: todayRange }),
      SecurityIncident.countDocuments({ createdAt: todayRange }),
      WatchmanAttendance.countDocuments({ createdAt: todayRange }),
    ]);

    const morningMilk =
      milkToday.find((item) => item._id === "MORNING") || {
        totalLiters: 0,
        recordCount: 0,
      };

    const eveningMilk =
      milkToday.find((item) => item._id === "EVENING") || {
        totalLiters: 0,
        recordCount: 0,
      };

    const lowStockFeedItems = await Feed.find({
      isActive: true,
      $expr: { $lte: ["$stockQuantity", "$lowStockThreshold"] },
    })
      .select("name category unit stockQuantity lowStockThreshold")
      .limit(5)
      .lean();

    const lowStockProductItems = await Product.find({
      isActive: true,
      $expr: { $lte: ["$stockQuantity", "$lowStockThreshold"] },
    })
      .select("name sku unit stockQuantity lowStockThreshold")
      .limit(5)
      .lean();

    return res.status(200).json({
      success: true,
      date: dateString,

      dashboard: {
        overview: {
          totalCows,
          healthyCows,
          cowsUnderTreatment,
          quarantinedCows,
          totalEmployees,
          activeEmployees,
          inactiveEmployees,
        },

        milkToday: {
          morningLiters: morningMilk.totalLiters,
          eveningLiters: eveningMilk.totalLiters,
          totalLiters:
            morningMilk.totalLiters + eveningMilk.totalLiters,
          recordCount:
            morningMilk.recordCount + eveningMilk.recordCount,
        },

        salesToday,
        salesThisMonth,

        inventory: {
          totalFeeds,
          lowStockFeeds,
          totalProducts,
          lowStockProducts,
          lowStockFeedItems,
          lowStockProductItems,
        },

        health: {
          openIssues: openHealthIssues,
          emergencyIssues: emergencyHealthIssues,
        },

        cleaning: {
          pendingTasks: pendingCleaningTasks,
          inProgressTasks: inProgressCleaningTasks,
          completedTasks: completedCleaningTasks,
          sanitationReportsToday,
        },

        security: {
          visitorsToday,
          vehiclesToday,
          deliveriesToday,
          incidentsToday,
          watchmenOnDutyToday,
        },
      },
    });
  } catch (error) {
    console.error("Owner dashboard error:", error);

    return res.status(500).json({
      success: false,
      message: "Failed to load owner dashboard",
      error: error.message,
    });
  }
};
