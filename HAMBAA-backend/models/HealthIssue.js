
const mongoose = require("mongoose");

const healthIssueSchema = new mongoose.Schema(
  {
    cow: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "Cow",
      required: true
    },

    reportedBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true
    },

    symptoms: {
      type: String,
      required: true,
      trim: true
    },

    severity: {
      type: String,
      enum: ["LOW", "MEDIUM", "HIGH", "EMERGENCY"],
      default: "MEDIUM"
    },

    observedAt: {
      type: Date,
      required: true
    },

    notes: {
      type: String,
      trim: true,
      default: ""
    },

    status: {
      type: String,
      enum: ["REPORTED", "UNDER_REVIEW", "RESOLVED"],
      default: "REPORTED"
    },

    reviewedBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      default: null
    },

    reviewedAt: {
      type: Date,
      default: null
    }
  },
  { timestamps: true }
);

healthIssueSchema.index({ cow: 1, createdAt: -1 });
healthIssueSchema.index({ status: 1, severity: 1 });

module.exports = mongoose.model("HealthIssue", healthIssueSchema);
