
const mongoose = require("mongoose");

const cowSchema = new mongoose.Schema(
  {
    tagId: {
      type: String,
      required: true,
      unique: true,
      trim: true,
      uppercase: true
    },

    name: {
      type: String,
      required: true,
      trim: true
    },

    breed: {
      type: String,
      required: true,
      trim: true
    },

    gender: {
      type: String,
      enum: ["MALE", "FEMALE"],
      required: true
    },

    dateOfBirth: {
      type: Date,
      default: null
    },

    weightKg: {
      type: Number,
      min: 0,
      default: null
    },

    color: {
      type: String,
      trim: true,
      default: ""
    },

    status: {
      type: String,
      enum: [
        "HEALTHY",
        "UNDER_TREATMENT",
        "QUARANTINED",
        "SOLD",
        "DECEASED"
      ],
      default: "HEALTHY"
    },

    assignedWorker: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      default: null
    },

    notes: {
      type: String,
      default: ""
    },

    isActive: {
      type: Boolean,
      default: true
    }
  },
  {
    timestamps: true
  }
);

cowSchema.index({ name: 1 });
cowSchema.index({ status: 1 });
cowSchema.index({ assignedWorker: 1 });

module.exports = mongoose.model("Cow", cowSchema);
