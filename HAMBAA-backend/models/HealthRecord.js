
const mongoose = require("mongoose");

const healthRecordSchema = new mongoose.Schema(
  {
    cow: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "Cow",
      required: true
    },

    issue: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "HealthIssue",
      default: null
    },

    recordedBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true
    },

    type: {
      type: String,
      enum: [
        "EXAMINATION",
        "TREATMENT",
        "VACCINATION",
        "VET_VISIT"
      ],
      required: true
    },

    recordDate: {
      type: Date,
      required: true
    },

    diagnosis: {
      type: String,
      trim: true,
      default: ""
    },

    treatment: {
      type: String,
      trim: true,
      default: ""
    },

    medication: {
      type: String,
      trim: true,
      default: ""
    },

    dosage: {
      type: String,
      trim: true,
      default: ""
    },

    veterinarian: {
      type: String,
      trim: true,
      default: ""
    },

    nextFollowUp: {
      type: Date,
      default: null
    },

    notes: {
      type: String,
      trim: true,
      default: ""
    }
  },
  { timestamps: true }
);

healthRecordSchema.index({ cow: 1, recordDate: -1 });
healthRecordSchema.index({ issue: 1 });

module.exports = mongoose.model("HealthRecord", healthRecordSchema);
