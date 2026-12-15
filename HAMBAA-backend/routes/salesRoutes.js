
const express = require("express");
const router = express.Router();

const {
  createProduct,
  getProducts,
  updateProduct,
  restockProduct,
  archiveProduct,

  createCustomer,
  getCustomers,
  updateCustomer,

  createSale,
  getSales,
  getSaleById,

  getDailySalesSummary,
  getMonthlySalesSummary,
} = require("../controllers/salesController");

const { protect, authorize } = require("../middleware/authMiddleware");

// All sales routes require authentication.
router.use(protect);

// ------------------------------
// SALES DASHBOARD
// ------------------------------
router.get(
  "/summary/daily",
  authorize("FARM_OWNER"),
  getDailySalesSummary
);

router.get(
  "/summary/monthly",
  authorize("FARM_OWNER"),
  getMonthlySalesSummary
);

// ------------------------------
// PRODUCT MANAGEMENT
// ------------------------------
router.post(
  "/products",
  authorize("FARM_OWNER"),
  createProduct
);

router.get(
  "/products",
  authorize("FARM_OWNER", "SALESMAN"),
  getProducts
);

router.put(
  "/products/:id",
  authorize("FARM_OWNER"),
  updateProduct
);

router.patch(
  "/products/:id/restock",
  authorize("FARM_OWNER"),
  restockProduct
);

router.delete(
  "/products/:id",
  authorize("FARM_OWNER"),
  archiveProduct
);

// ------------------------------
// CUSTOMER MANAGEMENT
// ------------------------------
router.post(
  "/customers",
  authorize("FARM_OWNER", "SALESMAN"),
  createCustomer
);

router.get(
  "/customers",
  authorize("FARM_OWNER", "SALESMAN"),
  getCustomers
);

router.put(
  "/customers/:id",
  authorize("FARM_OWNER"),
  updateCustomer
);

// ------------------------------
// SALES AND RECEIPTS
// ------------------------------
router.post(
  "/",
  authorize("FARM_OWNER", "SALESMAN"),
  createSale
);

router.get(
  "/",
  authorize("FARM_OWNER", "SALESMAN"),
  getSales
);

router.get(
  "/:id",
  authorize("FARM_OWNER", "SALESMAN"),
  getSaleById
);

module.exports = router;
