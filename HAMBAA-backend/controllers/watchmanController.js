
const mongoose = require("mongoose");

const VisitorLog = require("../models/VisitorLog");
const VehicleLog = require("../models/VehicleLog");
const DeliveryLog = require("../models/DeliveryLog");
const SecurityIncident = require("../models/SecurityIncident");
const WatchmanAttendance = require("../models/WatchmanAttendance");

const isValidId = (id) => mongoose.Types.ObjectId.isValid(id);

const isValidDate = (value) =>
  value && !Number.isNaN(new Date(value).getTime());

const getBangladeshDate = () =>
  new Intl.DateTimeFormat("en-CA", {
    timeZone: "Asia/Dhaka",
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
  }).format(new Date());

const getDateFilter = (fromDate, toDate, field) => {
  if (!fromDate && !toDate) return null;

  const filter = {};

  if (fromDate) {
    if (!isValidDate(fromDate)) {
      throw new Error("Invalid fromDate.");
    }
    filter.$gte = new Date(fromDate);
  }

  if (toDate) {
    if (!isValidDate(toDate)) {
      throw new Error("Invalid toDate.");
    }
    filter.$lte = new Date(toDate);
  }

  return { [field]: filter };
};

const getPagination = (query) => {
  const page = Math.max(parseInt(query.page, 10) || 1, 1);
  const limit = Math.min(
    Math.max(parseInt(query.limit, 10) || 20, 1),
    100
  );

  return {
    page,
    limit,
    skip: (page - 1) * limit,
  };
};

const getRecordFilter = (req) => {
  const filter = {};

  if (req.user.role === "WATCHMAN") {
    filter.recordedBy = req.user.id;
  }

  return filter;
};

// ==================================================
// 1. VISITOR MANAGEMENT
// ==================================================

// WATCHMAN: Create visitor entry
// POST /api/watchman/visitors
exports.createVisitorEntry = async (req, res) => {
  try {
    const { visitorName, phone, purpose, personToVisit, notes } =
      req.body;

    if (!visitorName || !purpose) {
      return res.status(400).json({
        success: false,
        message: "Visitor name and purpose are required.",
      });
    }

    const visitor = await VisitorLog.create({
      visitorName: visitorName.trim(),
      phone,
      purpose: purpose.trim(),
      personToVisit,
      notes,
      recordedBy: req.user.id,
    });

    return res.status(201).json({
      success: true,
      message: "Visitor entry recorded successfully.",
      visitor,
    });
  } catch (error) {
    console.error("Create visitor error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to record visitor.",
    });
  }
};

// OWNER: View all visitors
// WATCHMAN: View own visitor records
// GET /api/watchman/visitors
exports.getVisitors = async (req, res) => {
  try {
    const filter = getRecordFilter(req);

    const dateFilter = getDateFilter(
      req.query.fromDate,
      req.query.toDate,
      "entryAt"
    );

    if (dateFilter) Object.assign(filter, dateFilter);

    if (req.query.active === "true") filter.exitAt = null;
    if (req.query.active === "false") {
      filter.exitAt = { $ne: null };
    }

    const { page, limit, skip } = getPagination(req.query);

    const [visitors, total] = await Promise.all([
      VisitorLog.find(filter)
        .populate("recordedBy", "name email role")
        .sort({ entryAt: -1 })
        .skip(skip)
        .limit(limit),

      VisitorLog.countDocuments(filter),
    ]);

    return res.status(200).json({
      success: true,
      total,
      page,
      pages: Math.ceil(total / limit),
      visitors,
    });
  } catch (error) {
    console.error("Get visitors error:", error);
    return res.status(400).json({
      success: false,
      message: error.message || "Failed to retrieve visitors.",
    });
  }
};

// WATCHMAN: Record visitor exit
// PATCH /api/watchman/visitors/:id/exit
exports.exitVisitor = async (req, res) => {
  try {
    const { id } = req.params;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid visitor ID.",
      });
    }

    const visitor = await VisitorLog.findOne({
      _id: id,
      recordedBy: req.user.id,
    });

    if (!visitor) {
      return res.status(404).json({
        success: false,
        message: "Visitor record not found.",
      });
    }

    if (visitor.exitAt) {
      return res.status(400).json({
        success: false,
        message: "Visitor exit has already been recorded.",
      });
    }

    visitor.exitAt = new Date();
    await visitor.save();

    return res.status(200).json({
      success: true,
      message: "Visitor exit recorded successfully.",
      visitor,
    });
  } catch (error) {
    console.error("Visitor exit error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to record visitor exit.",
    });
  }
};

// ==================================================
// 2. VEHICLE MANAGEMENT
// ==================================================

// WATCHMAN: Record vehicle entry
// POST /api/watchman/vehicles
exports.createVehicleEntry = async (req, res) => {
  try {
    const {
      vehicleNumber,
      vehicleType,
      driverName,
      phone,
      purpose,
      notes,
    } = req.body;

    const allowedTypes = [
      "CAR",
      "MOTORCYCLE",
      "TRUCK",
      "VAN",
      "TRACTOR",
      "OTHER",
    ];

    if (
      !vehicleNumber ||
      !vehicleType ||
      !driverName ||
      !purpose
    ) {
      return res.status(400).json({
        success: false,
        message: "Vehicle number, type, driver name and purpose are required.",
      });
    }

    if (!allowedTypes.includes(vehicleType)) {
      return res.status(400).json({
        success: false,
        message: "Invalid vehicle type.",
      });
    }

    const vehicle = await VehicleLog.create({
      vehicleNumber: vehicleNumber.trim().toUpperCase(),
      vehicleType,
      driverName: driverName.trim(),
      phone,
      purpose: purpose.trim(),
      notes,
      recordedBy: req.user.id,
    });

    return res.status(201).json({
      success: true,
      message: "Vehicle entry recorded successfully.",
      vehicle,
    });
  } catch (error) {
    console.error("Create vehicle error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to record vehicle entry.",
    });
  }
};

// OWNER: All vehicles
// WATCHMAN: Own vehicle records
// GET /api/watchman/vehicles
exports.getVehicles = async (req, res) => {
  try {
    const filter = getRecordFilter(req);

    const dateFilter = getDateFilter(
      req.query.fromDate,
      req.query.toDate,
      "entryAt"
    );

    if (dateFilter) Object.assign(filter, dateFilter);

    if (req.query.active === "true") filter.exitAt = null;
    if (req.query.active === "false") {
      filter.exitAt = { $ne: null };
    }

    const { page, limit, skip } = getPagination(req.query);

    const [vehicles, total] = await Promise.all([
      VehicleLog.find(filter)
        .populate("recordedBy", "name email role")
        .sort({ entryAt: -1 })
        .skip(skip)
        .limit(limit),

      VehicleLog.countDocuments(filter),
    ]);

    return res.status(200).json({
      success: true,
      total,
      page,
      pages: Math.ceil(total / limit),
      vehicles,
    });
  } catch (error) {
    console.error("Get vehicles error:", error);
    return res.status(400).json({
      success: false,
      message: error.message || "Failed to retrieve vehicles.",
    });
  }
};

// WATCHMAN: Record vehicle exit
// PATCH /api/watchman/vehicles/:id/exit
exports.exitVehicle = async (req, res) => {
  try {
    const { id } = req.params;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid vehicle ID.",
      });
    }

    const vehicle = await VehicleLog.findOne({
      _id: id,
      recordedBy: req.user.id,
    });

    if (!vehicle) {
      return res.status(404).json({
        success: false,
        message: "Vehicle record not found.",
      });
    }

    if (vehicle.exitAt) {
      return res.status(400).json({
        success: false,
        message: "Vehicle exit has already been recorded.",
      });
    }

    vehicle.exitAt = new Date();
    await vehicle.save();

    return res.status(200).json({
      success: true,
      message: "Vehicle exit recorded successfully.",
      vehicle,
    });
  } catch (error) {
    console.error("Vehicle exit error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to record vehicle exit.",
    });
  }
};

// ==================================================
// 3. DELIVERY MANAGEMENT
// ==================================================

// WATCHMAN: Record incoming delivery
// POST /api/watchman/deliveries
exports.createDelivery = async (req, res) => {
  try {
    const {
      supplierName,
      deliveryType,
      description,
      quantity,
      unit,
      vehicleNumber,
      receivedByName,
      notes,
    } = req.body;

    const allowedTypes = [
      "FEED",
      "MEDICINE",
      "EQUIPMENT",
      "MILK",
      "OTHER",
    ];

    if (
      !supplierName ||
      !deliveryType ||
      !description ||
      !receivedByName
    ) {
      return res.status(400).json({
        success: false,
        message: "Supplier, delivery type, description and receiver name are required.",
      });
    }

    if (!allowedTypes.includes(deliveryType)) {
      return res.status(400).json({
        success: false,
        message: "Invalid delivery type.",
      });
    }

    if (
      quantity !== undefined &&
      quantity !== null &&
      (!Number.isFinite(Number(quantity)) || Number(quantity) < 0)
    ) {
      return res.status(400).json({
        success: false,
        message: "Quantity must be a non-negative number.",
      });
    }

    const delivery = await DeliveryLog.create({
      supplierName: supplierName.trim(),
      deliveryType,
      description: description.trim(),
      quantity:
        quantity === undefined || quantity === null
          ? null
          : Number(quantity),
      unit,
      vehicleNumber,
      receivedByName: receivedByName.trim(),
      notes,
      recordedBy: req.user.id,
    });

    return res.status(201).json({
      success: true,
      message: "Delivery recorded successfully.",
      delivery,
    });
  } catch (error) {
    console.error("Create delivery error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to record delivery.",
    });
  }
};

// OWNER: All deliveries
// WATCHMAN: Own deliveries
// GET /api/watchman/deliveries
exports.getDeliveries = async (req, res) => {
  try {
    const filter = getRecordFilter(req);

    const dateFilter = getDateFilter(
      req.query.fromDate,
      req.query.toDate,
      "deliveryAt"
    );

    if (dateFilter) Object.assign(filter, dateFilter);

    const { page, limit, skip } = getPagination(req.query);

    const [deliveries, total] = await Promise.all([
      DeliveryLog.find(filter)
        .populate("recordedBy", "name email role")
        .sort({ deliveryAt: -1 })
        .skip(skip)
        .limit(limit),

      DeliveryLog.countDocuments(filter),
    ]);

    return res.status(200).json({
      success: true,
      total,
      page,
      pages: Math.ceil(total / limit),
      deliveries,
    });
  } catch (error) {
    console.error("Get deliveries error:", error);
    return res.status(400).json({
      success: false,
      message: error.message || "Failed to retrieve deliveries.",
    });
  }
};

// ==================================================
// 4. SECURITY INCIDENT MANAGEMENT
// ==================================================

// WATCHMAN: Report incident
// POST /api/watchman/incidents
exports.createIncident = async (req, res) => {
  try {
    const {
      incidentType,
      severity,
      location,
      description,
      occurredAt,
    } = req.body;

    const allowedTypes = [
      "THEFT",
      "UNAUTHORIZED_ENTRY",
      "PROPERTY_DAMAGE",
      "ANIMAL_ESCAPE",
      "FIRE",
      "DISPUTE",
      "SUSPICIOUS_ACTIVITY",
      "OTHER",
    ];

    const allowedSeverities = [
      "LOW",
      "MEDIUM",
      "HIGH",
      "EMERGENCY",
    ];

    if (!incidentType || !location || !description) {
      return res.status(400).json({
        success: false,
        message: "Incident type, location and description are required.",
      });
    }

    if (!allowedTypes.includes(incidentType)) {
      return res.status(400).json({
        success: false,
        message: "Invalid incident type.",
      });
    }

    if (severity && !allowedSeverities.includes(severity)) {
      return res.status(400).json({
        success: false,
        message: "Invalid incident severity.",
      });
    }

    if (occurredAt && !isValidDate(occurredAt)) {
      return res.status(400).json({
        success: false,
        message: "Invalid incident date.",
      });
    }

    const incident = await SecurityIncident.create({
      incidentType,
      severity: severity || "MEDIUM",
      location: location.trim(),
      description: description.trim(),
      occurredAt: occurredAt ? new Date(occurredAt) : new Date(),
      reportedBy: req.user.id,
    });

    return res.status(201).json({
      success: true,
      message: "Security incident reported successfully.",
      incident,
    });
  } catch (error) {
    console.error("Create incident error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to report security incident.",
    });
  }
};

// OWNER: All incidents
// WATCHMAN: Own incidents
// GET /api/watchman/incidents
exports.getIncidents = async (req, res) => {
  try {
    const filter = {};

    if (req.user.role === "WATCHMAN") {
      filter.reportedBy = req.user.id;
    }

    if (req.query.status) {
      if (!["OPEN", "UNDER_REVIEW", "RESOLVED"].includes(req.query.status)) {
        return res.status(400).json({
          success: false,
          message: "Invalid incident status.",
        });
      }

      filter.status = req.query.status;
    }

    if (req.query.severity) {
      if (!["LOW", "MEDIUM", "HIGH", "EMERGENCY"].includes(req.query.severity)) {
        return res.status(400).json({
          success: false,
          message: "Invalid severity.",
        });
      }

      filter.severity = req.query.severity;
    }

    const dateFilter = getDateFilter(
      req.query.fromDate,
      req.query.toDate,
      "occurredAt"
    );

    if (dateFilter) Object.assign(filter, dateFilter);

    const { page, limit, skip } = getPagination(req.query);

    const [incidents, total] = await Promise.all([
      SecurityIncident.find(filter)
        .populate("reportedBy", "name email role")
        .populate("reviewedBy", "name email role")
        .sort({ occurredAt: -1 })
        .skip(skip)
        .limit(limit),

      SecurityIncident.countDocuments(filter),
    ]);

    return res.status(200).json({
      success: true,
      total,
      page,
      pages: Math.ceil(total / limit),
      incidents,
    });
  } catch (error) {
    console.error("Get incidents error:", error);
    return res.status(400).json({
      success: false,
      message: error.message || "Failed to retrieve incidents.",
    });
  }
};

// OWNER: Review or resolve incident
// PATCH /api/watchman/incidents/:id/review
exports.reviewIncident = async (req, res) => {
  try {
    const { id } = req.params;
    const { status, resolutionNotes } = req.body;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid incident ID.",
      });
    }

    if (!["UNDER_REVIEW", "RESOLVED"].includes(status)) {
      return res.status(400).json({
        success: false,
        message: "Status must be UNDER_REVIEW or RESOLVED.",
      });
    }

    if (
      status === "RESOLVED" &&
      (!resolutionNotes || !resolutionNotes.trim())
    ) {
      return res.status(400).json({
        success: false,
        message: "Resolution notes are required when resolving an incident.",
      });
    }

    const incident = await SecurityIncident.findById(id);

    if (!incident) {
      return res.status(404).json({
        success: false,
        message: "Incident not found.",
      });
    }

    if (incident.status === "RESOLVED") {
      return res.status(400).json({
        success: false,
        message: "Resolved incidents cannot be changed.",
      });
    }

    incident.status = status;
    incident.reviewedBy = req.user.id;

    if (resolutionNotes !== undefined) {
      incident.resolutionNotes = resolutionNotes.trim();
    }

    if (status === "RESOLVED") {
      incident.resolvedAt = new Date();
    }

    await incident.save();

    return res.status(200).json({
      success: true,
      message: "Incident review updated successfully.",
      incident,
    });
  } catch (error) {
    console.error("Review incident error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to review incident.",
    });
  }
};

// ==================================================
// 5. WATCHMAN ATTENDANCE
// ==================================================

// WATCHMAN: Check in
// POST /api/watchman/attendance/check-in
exports.checkIn = async (req, res) => {
  try {
    const today = getBangladeshDate();

    const existing = await WatchmanAttendance.findOne({
      watchman: req.user.id,
      date: today,
    });

    if (existing) {
      return res.status(409).json({
        success: false,
        message: "You have already checked in today.",
        attendance: existing,
      });
    }

    const attendance = await WatchmanAttendance.create({
      watchman: req.user.id,
      date: today,
      checkIn: new Date(),
    });

    return res.status(201).json({
      success: true,
      message: "Check-in recorded successfully.",
      attendance,
    });
  } catch (error) {
    console.error("Check-in error:", error);

    if (error.code === 11000) {
      return res.status(409).json({
        success: false,
        message: "Attendance has already been recorded today.",
      });
    }

    return res.status(500).json({
      success: false,
      message: "Failed to record check-in.",
    });
  }
};

// WATCHMAN: Check out
// PATCH /api/watchman/attendance/check-out
exports.checkOut = async (req, res) => {
  try {
    const today = getBangladeshDate();

    const attendance = await WatchmanAttendance.findOne({
      watchman: req.user.id,
      date: today,
    });

    if (!attendance) {
      return res.status(404).json({
        success: false,
        message: "Please check in before checking out.",
      });
    }

    if (attendance.checkOut) {
      return res.status(409).json({
        success: false,
        message: "You have already checked out today.",
        attendance,
      });
    }

    if (req.body.notes !== undefined) {
      attendance.notes = req.body.notes;
    }

    attendance.checkOut = new Date();
    await attendance.save();

    return res.status(200).json({
      success: true,
      message: "Check-out recorded successfully.",
      attendance,
    });
  } catch (error) {
    console.error("Check-out error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to record check-out.",
    });
  }
};

// OWNER: All attendance
// WATCHMAN: Own attendance
// GET /api/watchman/attendance
exports.getAttendance = async (req, res) => {
  try {
    const filter = {};

    if (req.user.role === "WATCHMAN") {
      filter.watchman = req.user.id;
    }

    if (req.query.watchmanId) {
      if (req.user.role !== "FARM_OWNER") {
        return res.status(403).json({
          success: false,
          message: "Only the Farm Owner can filter by Watchman ID.",
        });
      }

      if (!isValidId(req.query.watchmanId)) {
        return res.status(400).json({
          success: false,
          message: "Invalid Watchman ID.",
        });
      }

      filter.watchman = req.query.watchmanId;
    }

    if (req.query.date) {
      filter.date = req.query.date;
    }

    const { page, limit, skip } = getPagination(req.query);

    const [records, total] = await Promise.all([
      WatchmanAttendance.find(filter)
        .populate("watchman", "name email role")
        .sort({ date: -1 })
        .skip(skip)
        .limit(limit),

      WatchmanAttendance.countDocuments(filter),
    ]);

    return res.status(200).json({
      success: true,
      total,
      page,
      pages: Math.ceil(total / limit),
      attendance: records,
    });
  } catch (error) {
    console.error("Get attendance error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to retrieve attendance.",
    });
  }
};

// ==================================================
// 6. OWNER SECURITY DASHBOARD SUMMARY
// GET /api/watchman/summary
// ==================================================
exports.getWatchmanSummary = async (req, res) => {
  try {
    const today = getBangladeshDate();

    const start = new Date(`${today}T00:00:00.000+06:00`);
    const end = new Date(`${today}T00:00:00.000+06:00`);
    end.setDate(end.getDate() + 1);

    const [
      visitorsToday,
      activeVisitors,
      vehiclesToday,
      activeVehicles,
      deliveriesToday,
      incidentsToday,
      openIncidents,
      watchmanAttendance,
    ] = await Promise.all([
      VisitorLog.countDocuments({
        entryAt: { $gte: start, $lt: end },
      }),

      VisitorLog.countDocuments({ exitAt: null }),

      VehicleLog.countDocuments({
        entryAt: { $gte: start, $lt: end },
      }),

      VehicleLog.countDocuments({ exitAt: null }),

      DeliveryLog.countDocuments({
        deliveryAt: { $gte: start, $lt: end },
      }),

      SecurityIncident.countDocuments({
        occurredAt: { $gte: start, $lt: end },
      }),

      SecurityIncident.countDocuments({
        status: { $ne: "RESOLVED" },
      }),

      WatchmanAttendance.countDocuments({ date: today }),
    ]);

    return res.status(200).json({
      success: true,
      date: today,
      summary: {
        visitorsToday,
        activeVisitors,
        vehiclesToday,
        activeVehicles,
        deliveriesToday,
        incidentsToday,
        openIncidents,
        watchmanAttendance,
      },
    });
  } catch (error) {
    console.error("Watchman summary error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to generate Watchman summary.",
    });
  }
};
