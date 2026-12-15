
const mongoose = require("mongoose");
const crypto = require("crypto");

const Product = require("../models/Product");
const Customer = require("../models/Customer");
const Sale = require("../models/Sale");

const isValidId = (id) => mongoose.Types.ObjectId.isValid(id);

const roundMoney = (value) =>
  Math.round((value + Number.EPSILON) * 100) / 100;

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

const getBangladeshDate = () =>
  new Intl.DateTimeFormat("en-CA", {
    timeZone: "Asia/Dhaka",
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
  }).format(new Date());

const getBangladeshDayRange = (dateString) => {
  const start = new Date(`${dateString}T00:00:00+06:00`);
  const end = new Date(start.getTime() + 24 * 60 * 60 * 1000);
  return { start, end };
};

// ==================================================
// 1. CREATE PRODUCT (OWNER)
// POST /api/sales/products
// ==================================================
exports.createProduct = async (req, res) => {
  try {
    const {
      name,
      sku,
      category,
      description,
      unit,
      salePrice,
      stockQuantity,
      lowStockThreshold,
    } = req.body;

    const allowedUnits = [
      "KG", "GRAM", "LITER", "ML", "PIECE", "BAG", "OTHER",
    ];

    if (
      !name ||
      !sku ||
      !category ||
      !unit ||
      salePrice === undefined ||
      stockQuantity === undefined
    ) {
      return res.status(400).json({
        success: false,
        message: "Name, SKU, category, unit, price and stock are required.",
      });
    }

    if (!allowedUnits.includes(unit)) {
      return res.status(400).json({
        success: false,
        message: "Invalid product unit.",
      });
    }

    if (
      !Number.isFinite(Number(salePrice)) ||
      Number(salePrice) < 0 ||
      !Number.isFinite(Number(stockQuantity)) ||
      Number(stockQuantity) < 0
    ) {
      return res.status(400).json({
        success: false,
        message: "Price and stock must be valid non-negative numbers.",
      });
    }

    const product = await Product.create({
      name: name.trim(),
      sku: sku.trim().toUpperCase(),
      category: category.trim(),
      description,
      unit,
      salePrice: Number(salePrice),
      stockQuantity: Number(stockQuantity),
      lowStockThreshold:
        lowStockThreshold === undefined
          ? 5
          : Number(lowStockThreshold),
      createdBy: req.user.id,
    });

    return res.status(201).json({
      success: true,
      message: "Product created successfully.",
      product,
    });
  } catch (error) {
    console.error("Create product error:", error);

    if (error.code === 11000) {
      return res.status(409).json({
        success: false,
        message: "A product with this SKU already exists.",
      });
    }

    return res.status(500).json({
      success: false,
      message: "Failed to create product.",
    });
  }
};

// ==================================================
// 2. GET PRODUCTS (OWNER AND SALESMAN)
// GET /api/sales/products
// ==================================================
exports.getProducts = async (req, res) => {
  try {
    const filter = { isActive: true };

    if (req.query.category) {
      filter.category = req.query.category;
    }

    if (req.query.search) {
      const search = req.query.search.trim().replace(
        /[.*+?^${}()|[\]\\]/g,
        "\\$&"
      );

      filter.$or = [
        { name: { $regex: search, $options: "i" } },
        { sku: { $regex: search, $options: "i" } },
      ];
    }

    if (req.query.lowStock === "true") {
      filter.$expr = {
        $lte: ["$stockQuantity", "$lowStockThreshold"],
      };
    }

    const { page, limit, skip } = getPagination(req.query);

    const [products, total] = await Promise.all([
      Product.find(filter)
        .sort({ name: 1 })
        .skip(skip)
        .limit(limit),

      Product.countDocuments(filter),
    ]);

    return res.status(200).json({
      success: true,
      total,
      page,
      pages: Math.ceil(total / limit),
      products,
    });
  } catch (error) {
    console.error("Get products error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to retrieve products.",
    });
  }
};

// ==================================================
// 3. UPDATE PRODUCT (OWNER)
// PUT /api/sales/products/:id
// ==================================================
exports.updateProduct = async (req, res) => {
  try {
    const { id } = req.params;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid product ID.",
      });
    }

    const product = await Product.findOne({
      _id: id,
      isActive: true,
    });

    if (!product) {
      return res.status(404).json({
        success: false,
        message: "Product not found.",
      });
    }

    const allowedFields = [
      "name",
      "sku",
      "category",
      "description",
      "unit",
      "salePrice",
      "lowStockThreshold",
    ];

    for (const field of allowedFields) {
      if (req.body[field] === undefined) continue;

      if (["salePrice", "lowStockThreshold"].includes(field)) {
        const value = Number(req.body[field]);

        if (!Number.isFinite(value) || value < 0) {
          return res.status(400).json({
            success: false,
            message: `${field} must be a non-negative number.`,
          });
        }

        product[field] = value;
      } else if (field === "unit") {
        if (
          !["KG", "GRAM", "LITER", "ML", "PIECE", "BAG", "OTHER"].includes(
            req.body.unit
          )
        ) {
          return res.status(400).json({
            success: false,
            message: "Invalid product unit.",
          });
        }

        product.unit = req.body.unit;
      } else if (field === "sku") {
        product.sku = String(req.body.sku).trim().toUpperCase();
      } else if (field === "name" || field === "category") {
        if (!String(req.body[field]).trim()) {
          return res.status(400).json({
            success: false,
            message: `${field} cannot be empty.`,
          });
        }

        product[field] = String(req.body[field]).trim();
      } else {
        product[field] = req.body[field];
      }
    }

    await product.save();

    return res.status(200).json({
      success: true,
      message: "Product updated successfully.",
      product,
    });
  } catch (error) {
    console.error("Update product error:", error);

    if (error.code === 11000) {
      return res.status(409).json({
        success: false,
        message: "This SKU is already used by another product.",
      });
    }

    return res.status(500).json({
      success: false,
      message: "Failed to update product.",
    });
  }
};

// ==================================================
// 4. RESTOCK PRODUCT (OWNER)
// PATCH /api/sales/products/:id/restock
// ==================================================
exports.restockProduct = async (req, res) => {
  try {
    const { id } = req.params;
    const { quantity } = req.body;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid product ID.",
      });
    }

    const amount = Number(quantity);

    if (!Number.isFinite(amount) || amount <= 0) {
      return res.status(400).json({
        success: false,
        message: "Restock quantity must be greater than zero.",
      });
    }

    const product = await Product.findOneAndUpdate(
      { _id: id, isActive: true },
      { $inc: { stockQuantity: amount } },
      { new: true, runValidators: true }
    );

    if (!product) {
      return res.status(404).json({
        success: false,
        message: "Product not found.",
      });
    }

    return res.status(200).json({
      success: true,
      message: "Product restocked successfully.",
      product,
    });
  } catch (error) {
    console.error("Restock product error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to restock product.",
    });
  }
};

// ==================================================
// 5. ARCHIVE PRODUCT (OWNER)
// DELETE /api/sales/products/:id
// ==================================================
exports.archiveProduct = async (req, res) => {
  try {
    const { id } = req.params;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid product ID.",
      });
    }

    const product = await Product.findOneAndUpdate(
      { _id: id, isActive: true },
      { isActive: false },
      { new: true }
    );

    if (!product) {
      return res.status(404).json({
        success: false,
        message: "Product not found.",
      });
    }

    return res.status(200).json({
      success: true,
      message: "Product archived successfully.",
    });
  } catch (error) {
    console.error("Archive product error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to archive product.",
    });
  }
};

// ==================================================
// 6. CREATE CUSTOMER (OWNER OR SALESMAN)
// POST /api/sales/customers
// ==================================================
exports.createCustomer = async (req, res) => {
  try {
    const { name, phone, email, address, notes } = req.body;

    if (!name || !name.trim()) {
      return res.status(400).json({
        success: false,
        message: "Customer name is required.",
      });
    }

    const customer = await Customer.create({
      name: name.trim(),
      phone,
      email,
      address,
      notes,
      createdBy: req.user.id,
    });

    return res.status(201).json({
      success: true,
      message: "Customer created successfully.",
      customer,
    });
  } catch (error) {
    console.error("Create customer error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to create customer.",
    });
  }
};

// ==================================================
// 7. GET CUSTOMERS
// GET /api/sales/customers
// ==================================================
exports.getCustomers = async (req, res) => {
  try {
    const filter = { isActive: true };

    if (req.query.search) {
      const search = req.query.search.trim().replace(
        /[.*+?^${}()|[\]\\]/g,
        "\\$&"
      );

      filter.$or = [
        { name: { $regex: search, $options: "i" } },
        { phone: { $regex: search, $options: "i" } },
        { email: { $regex: search, $options: "i" } },
      ];
    }

    const { page, limit, skip } = getPagination(req.query);

    const [customers, total] = await Promise.all([
      Customer.find(filter)
        .populate("createdBy", "name email role")
        .sort({ createdAt: -1 })
        .skip(skip)
        .limit(limit),

      Customer.countDocuments(filter),
    ]);

    return res.status(200).json({
      success: true,
      total,
      page,
      pages: Math.ceil(total / limit),
      customers,
    });
  } catch (error) {
    console.error("Get customers error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to retrieve customers.",
    });
  }
};

// ==================================================
// 8. UPDATE CUSTOMER (OWNER)
// PUT /api/sales/customers/:id
// ==================================================
exports.updateCustomer = async (req, res) => {
  try {
    const { id } = req.params;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid customer ID.",
      });
    }

    const allowedFields = ["name", "phone", "email", "address", "notes"];
    const updates = {};

    for (const field of allowedFields) {
      if (req.body[field] !== undefined) {
        updates[field] = req.body[field];
      }
    }

    if (
      updates.name !== undefined &&
      !String(updates.name).trim()
    ) {
      return res.status(400).json({
        success: false,
        message: "Customer name cannot be empty.",
      });
    }

    if (updates.name !== undefined) {
      updates.name = String(updates.name).trim();
    }

    if (updates.email !== undefined) {
      updates.email = String(updates.email).trim().toLowerCase();
    }

    const customer = await Customer.findOneAndUpdate(
      { _id: id, isActive: true },
      { $set: updates },
      { new: true, runValidators: true }
    );

    if (!customer) {
      return res.status(404).json({
        success: false,
        message: "Customer not found.",
      });
    }

    return res.status(200).json({
      success: true,
      message: "Customer updated successfully.",
      customer,
    });
  } catch (error) {
    console.error("Update customer error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to update customer.",
    });
  }
};

// ==================================================
// 9. CREATE SALE (OWNER OR SALESMAN)
// POST /api/sales
// Stock deduction and sale creation are transactional.
// ==================================================
exports.createSale = async (req, res) => {
  const session = await mongoose.startSession();

  try {
    await session.startTransaction();

    const {
      customerId,
      customerName,
      customerPhone,
      items,
      discount = 0,
      paidAmount,
      paymentMethod,
      notes,
    } = req.body;

    if (!Array.isArray(items) || items.length === 0) {
      return res.status(400).json({
        success: false,
        message: "At least one sale item is required.",
      });
    }

    if (
      !["CASH", "BKASH", "BANK", "CARD", "OTHER"].includes(paymentMethod)
    ) {
      return res.status(400).json({
        success: false,
        message: "A valid payment method is required.",
      });
    }

    const discountValue = Number(discount);
    const paidValue = Number(paidAmount);

    if (!Number.isFinite(discountValue) || discountValue < 0) {
      return res.status(400).json({
        success: false,
        message: "Discount must be a non-negative number.",
      });
    }

    if (!Number.isFinite(paidValue) || paidValue < 0) {
      return res.status(400).json({
        success: false,
        message: "Paid amount must be a non-negative number.",
      });
    }

    if (customerId && !isValidId(customerId)) {
      return res.status(400).json({
        success: false,
        message: "Invalid customer ID.",
      });
    }

    // Merge duplicate product IDs so stock is deducted correctly.
    const quantities = new Map();

    for (const item of items) {
      if (!item.productId || !isValidId(item.productId)) {
        return res.status(400).json({
          success: false,
          message: "Every item needs a valid productId.",
        });
      }

      const quantity = Number(item.quantity);

      if (!Number.isFinite(quantity) || quantity <= 0) {
        return res.status(400).json({
          success: false,
          message: "Every item needs a quantity greater than zero.",
        });
      }

      const key = item.productId.toString();
      quantities.set(
        key,
        (quantities.get(key) || 0) + quantity
      );
    }

    let customer = null;

    if (customerId) {
      customer = await Customer.findOne({
        _id: customerId,
        isActive: true,
      }).session(session);

      if (!customer) {
        await session.abortTransaction();

        return res.status(404).json({
          success: false,
          message: "Customer not found or inactive.",
        });
      }
    }

    const saleItems = [];
    let subtotal = 0;

    for (const [productId, quantity] of quantities.entries()) {
      const product = await Product.findOne({
        _id: productId,
        isActive: true,
      }).session(session);

      if (!product) {
        await session.abortTransaction();

        return res.status(404).json({
          success: false,
          message: `Product not found: ${productId}`,
        });
      }

      if (product.stockQuantity < quantity) {
        await session.abortTransaction();

        return res.status(400).json({
          success: false,
          message: `Insufficient stock for ${product.name}. Available: ${product.stockQuantity}, requested: ${quantity}.`,
        });
      }

      const lineTotal = roundMoney(quantity * product.salePrice);
      subtotal = roundMoney(subtotal + lineTotal);

      saleItems.push({
        product: product._id,
        productName: product.name,
        sku: product.sku,
        quantity,
        unit: product.unit,
        unitPrice: product.salePrice,
        lineTotal,
      });
    }

    const totalAmount = roundMoney(subtotal - discountValue);

    if (discountValue > subtotal) {
      await session.abortTransaction();

      return res.status(400).json({
        success: false,
        message: "Discount cannot be greater than subtotal.",
      });
    }

    if (paidValue > totalAmount) {
      await session.abortTransaction();

      return res.status(400).json({
        success: false,
        message: "Paid amount cannot be greater than total amount.",
      });
    }

    const dueAmount = roundMoney(totalAmount - paidValue);

    const paymentStatus =
      dueAmount === 0
        ? "PAID"
        : paidValue > 0
          ? "PARTIAL"
          : "UNPAID";

    const finalCustomerName = customer
      ? customer.name
      : (customerName || "Walk-in Customer").trim();

    const finalCustomerPhone = customer
      ? customer.phone
      : (customerPhone || "");

    const receiptNumber =
      `HAM-${Date.now()}-${crypto.randomBytes(3).toString("hex").toUpperCase()}`;



    // Conditional stock deduction protects against concurrent overselling.
    for (const item of saleItems) {
      const stockUpdate = await Product.updateOne(
        {
          _id: item.product,
          isActive: true,
          stockQuantity: { $gte: item.quantity },
        },
        {
          $inc: { stockQuantity: -item.quantity },
        },
        { session }
      );

      if (stockUpdate.modifiedCount !== 1) {
        throw new Error(
          `Stock changed or became insufficient for ${item.productName}. Please retry the sale.`
        );
      }
    }

    const [sale] = await Sale.create(
      [
        {
          receiptNumber,
          customer: customer ? customer._id : null,
          customerName: finalCustomerName,
          customerPhone: finalCustomerPhone,
          items: saleItems,
          subtotal,
          discount: discountValue,
          totalAmount,
          paidAmount: paidValue,
          dueAmount,
          paymentStatus,
          paymentMethod,
          notes,
          soldBy: req.user.id,
          soldAt: new Date(),
        },
      ],
      { session }
    );

    await session.commitTransaction();

    const populatedSale = await Sale.findById(sale._id)
      .populate("customer", "name phone email")
      .populate("soldBy", "name email role");

    return res.status(201).json({
      success: true,
      message: "Sale created and stock updated successfully.",
      sale: populatedSale,
    });
  } catch (error) {
    if (session.inTransaction()) {
      await session.abortTransaction();
    }

    console.error("Create sale error:", error);

    if (error.code === 11000) {
      return res.status(409).json({
        success: false,
        message: "Receipt number conflict. Please retry the sale.",
      });
    }

    return res.status(500).json({
      success: false,
      message: error.message || "Failed to create sale.",
    });
  } finally {
    await session.endSession();
  }
};

// ==================================================
// 10. GET SALES HISTORY
// OWNER: All sales
// SALESMAN: Own sales
// GET /api/sales
// ==================================================
exports.getSales = async (req, res) => {
  try {
    const filter = {};

    if (req.user.role === "SALESMAN") {
      filter.soldBy = req.user.id;
    }

    if (req.query.paymentStatus) {
      if (!["PAID", "PARTIAL", "UNPAID"].includes(req.query.paymentStatus)) {
        return res.status(400).json({
          success: false,
          message: "Invalid payment status.",
        });
      }

      filter.paymentStatus = req.query.paymentStatus;
    }

    if (req.query.receiptNumber) {
      filter.receiptNumber = {
        $regex: req.query.receiptNumber.trim().replace(
          /[.*+?^${}()|[\]\\]/g,
          "\\$&"
        ),
        $options: "i",
      };
    }

    if (req.query.fromDate || req.query.toDate) {
      filter.soldAt = {};

      if (req.query.fromDate) {
        const from = new Date(req.query.fromDate);
        if (Number.isNaN(from.getTime())) {
          return res.status(400).json({
            success: false,
            message: "Invalid fromDate.",
          });
        }
        filter.soldAt.$gte = from;
      }

      if (req.query.toDate) {
        const to = new Date(req.query.toDate);
        if (Number.isNaN(to.getTime())) {
          return res.status(400).json({
            success: false,
            message: "Invalid toDate.",
          });
        }
        filter.soldAt.$lte = to;
      }
    }

    const { page, limit, skip } = getPagination(req.query);

    const [sales, total] = await Promise.all([
      Sale.find(filter)
        .populate("customer", "name phone")
        .populate("soldBy", "name email role")
        .sort({ soldAt: -1 })
        .skip(skip)
        .limit(limit),

      Sale.countDocuments(filter),
    ]);

    return res.status(200).json({
      success: true,
      total,
      page,
      pages: Math.ceil(total / limit),
      sales,
    });
  } catch (error) {
    console.error("Get sales error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to retrieve sales.",
    });
  }
};

// ==================================================
// 11. GET ONE SALE / RECEIPT
// OWNER: Any sale
// SALESMAN: Own sale
// GET /api/sales/:id
// ==================================================
exports.getSaleById = async (req, res) => {
  try {
    const { id } = req.params;

    if (!isValidId(id)) {
      return res.status(400).json({
        success: false,
        message: "Invalid sale ID.",
      });
    }

    const filter = { _id: id };

    if (req.user.role === "SALESMAN") {
      filter.soldBy = req.user.id;
    }

    const sale = await Sale.findOne(filter)
      .populate("customer", "name phone email address")
      .populate("soldBy", "name email role");

    if (!sale) {
      return res.status(404).json({
        success: false,
        message: "Sale or receipt not found.",
      });
    }

    return res.status(200).json({
      success: true,
      sale,
    });
  } catch (error) {
    console.error("Get sale error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to retrieve sale.",
    });
  }
};

// ==================================================
// 12. DAILY SALES SUMMARY (OWNER)
// GET /api/sales/summary/daily?date=YYYY-MM-DD
// ==================================================
exports.getDailySalesSummary = async (req, res) => {
  try {
    const date = req.query.date || getBangladeshDate();

    if (!/^\d{4}-\d{2}-\d{2}$/.test(date)) {
      return res.status(400).json({
        success: false,
        message: "Date must use YYYY-MM-DD format.",
      });
    }

    const { start, end } = getBangladeshDayRange(date);

    const [result] = await Sale.aggregate([
      {
        $match: {
          soldAt: { $gte: start, $lt: end },
        },
      },
      {
        $group: {
          _id: null,
          saleCount: { $sum: 1 },
          totalSales: { $sum: "$totalAmount" },
          totalCollected: { $sum: "$paidAmount" },
          totalDue: { $sum: "$dueAmount" },
        },
      },
    ]);

    return res.status(200).json({
      success: true,
      date,
      summary: {
        saleCount: result?.saleCount || 0,
        totalSales: roundMoney(result?.totalSales || 0),
        totalCollected: roundMoney(result?.totalCollected || 0),
        totalDue: roundMoney(result?.totalDue || 0),
      },
    });
  } catch (error) {
    console.error("Daily sales summary error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to generate daily sales summary.",
    });
  }
};

// ==================================================
// 13. MONTHLY SALES SUMMARY (OWNER)
// GET /api/sales/summary/monthly?month=YYYY-MM
// ==================================================
exports.getMonthlySalesSummary = async (req, res) => {
  try {
    const month = req.query.month ||
      getBangladeshDate().slice(0, 7);

    if (!/^\d{4}-(0[1-9]|1[0-2])$/.test(month)) {
      return res.status(400).json({
        success: false,
        message: "Month must use YYYY-MM format.",
      });
    }

    const start = new Date(`${month}-01T00:00:00+06:00`);

    const [year, monthNumber] = month.split("-").map(Number);

    const nextMonth = new Date(
      Date.UTC(year, monthNumber, 1) - 6 * 60 * 60 * 1000
    );

    const [result] = await Sale.aggregate([
      {
        $match: {
          soldAt: { $gte: start, $lt: nextMonth },
        },
      },
      {
        $group: {
          _id: null,
          saleCount: { $sum: 1 },
          totalSales: { $sum: "$totalAmount" },
          totalCollected: { $sum: "$paidAmount" },
          totalDue: { $sum: "$dueAmount" },
        },
      },
    ]);

    return res.status(200).json({
      success: true,
      month,
      summary: {
        saleCount: result?.saleCount || 0,
        totalSales: roundMoney(result?.totalSales || 0),
        totalCollected: roundMoney(result?.totalCollected || 0),
        totalDue: roundMoney(result?.totalDue || 0),
      },
    });
  } catch (error) {
    console.error("Monthly sales summary error:", error);
    return res.status(500).json({
      success: false,
      message: "Failed to generate monthly sales summary.",
    });
  }
};
