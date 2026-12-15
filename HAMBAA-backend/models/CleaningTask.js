
const mongoose = require("mongoose");

const cleaningTaskSchema = new mongoose.Schema(
  {
    title: {
      type: String,
      required: true,
      trim: true,
    },

    description: {
      type: String,
      trim: true,
      default: "",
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

    assignedTo: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true,
    },

    createdBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true,
    },

    scheduledDate: {
      type: Date,
      required: true,
    },

    dueDate: {
      type: Date,
      required: true,
    },

    priority: {
      type: String,
      enum: ["LOW", "MEDIUM", "HIGH"],
      default: "MEDIUM",
    },

    status: {
      type: String,
      enum: ["PENDING", "IN_PROGRESS", "COMPLETED"],
      default: "PENDING",
    },

    completionNotes: {
      type: String,
      trim: true,
      default: "",
    },

    completedAt: {
      type: Date,
      default: null,
    },

    isActive: {
      type: Boolean,
      default: true,
    },
  },
  {
    timestamps: true,
  }
);

cleaningTaskSchema.index({ assignedTo: 1, status: 1 });
cleaningTaskSchema.index({ dueDate: 1, status: 1 });

module.exports = mongoose.model("CleaningTask", cleaningTaskSchema);
