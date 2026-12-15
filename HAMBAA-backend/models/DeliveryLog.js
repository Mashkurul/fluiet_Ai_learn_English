
const mongoose = require("mongoose");

const deliveryLogSchema = new mongoose.Schema(
  {
    supplierName: {
      type: String,
      required: true,
      trim: true,
    },

    deliveryType: {
      type: String,
      required: true,
      enum: [
        "FEED",
        "MEDICINE",
        "EQUIPMENT",
        "MILK",
        "OTHER",
      ],
    },

    description: {
      type: String,
      required: true,
      trim: true,
    },

    quantity: {
      type: Number,
      min: 0,
      default: null,
    },

    unit: {
      type: String,
      trim: true,
      default: "",
    },

    vehicleNumber: {
      type: String,
      trim: true,
      uppercase: true,
      default: "",
    },

    receivedByName: {
      type: String,
      required: true,
      trim: true,
    },

    deliveryAt: {
      type: Date,
      default: Date.now,
      required: true,
    },

    notes: {
      type: String,
      trim: true,
      default: "",
    },

    recordedBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true,
    },
  },
  { timestamps: true }
);

deliveryLogSchema.index({ deliveryAt: -1 });
deliveryLogSchema.index({ recordedBy: 1, deliveryAt: -1 });

module.exports = mongoose.model("DeliveryLog", deliveryLogSchema);
