
const mongoose = require("mongoose");

const sanitationReportSchema = new mongoose.Schema(
  {
    task: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "CleaningTask",
      required: true,
      unique: true,
    },

    area: {
      type: String,
      required: true,
      enum: [
        "COW_SHED",
        "FEED_STORAGE",
        "MILKING_AREA",
        "WATER_AREA",
        "WASTE_AREA",
        "OTHER",
      ],
    },

    performedBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true,
    },

    reportDate: {
      type: Date,
      required: true,
      default: Date.now,
    },

    checklist: [
      {
        item: {
          type: String,
          required: true,
          trim: true,
        },

        completed: {
          type: Boolean,
          default: false,
        },
      },
    ],

    observations: {
      type: String,
      trim: true,
      default: "",
    },

    notes: {
      type: String,
      trim: true,
      default: "",
    },
  },
  {
    timestamps: true,
  }
);

sanitationReportSchema.index({ performedBy: 1, reportDate: -1 });

module.exports = mongoose.model(
  "SanitationReport",
  sanitationReportSchema
);
