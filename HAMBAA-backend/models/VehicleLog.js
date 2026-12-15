
const mongoose = require("mongoose");

const vehicleLogSchema = new mongoose.Schema(
  {
    vehicleNumber: {
      type: String,
      required: true,
      trim: true,
      uppercase: true,
    },

    vehicleType: {
      type: String,
      required: true,
      enum: [
        "CAR",
        "MOTORCYCLE",
        "TRUCK",
        "VAN",
        "TRACTOR",
        "OTHER",
      ],
    },

    driverName: {
      type: String,
      required: true,
      trim: true,
    },

    phone: {
      type: String,
      trim: true,
      default: "",
    },

    purpose: {
      type: String,
      required: true,
      trim: true,
    },

    entryAt: {
      type: Date,
      default: Date.now,
      required: true,
    },

    exitAt: {
      type: Date,
      default: null,
    },

    recordedBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true,
    },

    notes: {
      type: String,
      trim: true,
      default: "",
    },
  },
  { timestamps: true }
);

vehicleLogSchema.index({ entryAt: -1 });
vehicleLogSchema.index({ vehicleNumber: 1, entryAt: -1 });

module.exports = mongoose.model("VehicleLog", vehicleLogSchema);
