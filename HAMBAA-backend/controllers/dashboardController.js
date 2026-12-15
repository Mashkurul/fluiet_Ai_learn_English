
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

const STAFF_ROLES = [
  "COW_WORKER",
  "CLEANER",
  "WATCHMAN",
  "SALESMAN",
];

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
