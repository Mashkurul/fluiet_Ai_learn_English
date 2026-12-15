
const mongoose = require("mongoose");

const securityIncidentSchema = new mongoose.Schema(
  {
    incidentType: {
      type: String,
      required: true,
      enum: [
        "THEFT",
        "UNAUTHORIZED_ENTRY",
        "PROPERTY_DAMAGE",
        "ANIMAL_ESCAPE",
        "FIRE",
        "DISPUTE",
        "SUSPICIOUS_ACTIVITY",
        "OTHER",
      ],
    },

    severity: {
      type: String,
      enum: ["LOW", "MEDIUM", "HIGH", "EMERGENCY"],
      default: "MEDIUM",
    },

    location: {
      type: String,
      required: true,
      trim: true,
    },

    description: {
      type: String,
      required: true,
      trim: true,
    },

    occurredAt: {
      type: Date,
      default: Date.now,
      required: true,
    },

    reportedBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true,
    },

    status: {
      type: String,
      enum: ["OPEN", "UNDER_REVIEW", "RESOLVED"],
      default: "OPEN",
    },

    resolutionNotes: {
      type: String,
      trim: true,
      default: "",
    },

    reviewedBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      default: null,
    },

    resolvedAt: {
      type: Date,
      default: null,
    },
  },
  { timestamps: true }
);

securityIncidentSchema.index({ status: 1, occurredAt: -1 });
securityIncidentSchema.index({ reportedBy: 1, occurredAt: -1 });

module.exports = mongoose.model(
  "SecurityIncident",
  securityIncidentSchema
);
