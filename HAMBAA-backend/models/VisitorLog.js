
const mongoose = require("mongoose");

const visitorLogSchema = new mongoose.Schema(
  {
    visitorName: {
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

    personToVisit: {
      type: String,
      trim: true,
      default: "",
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

visitorLogSchema.index({ entryAt: -1 });
visitorLogSchema.index({ recordedBy: 1, entryAt: -1 });

module.exports = mongoose.model("VisitorLog", visitorLogSchema);

