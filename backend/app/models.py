from datetime import datetime
from sqlalchemy import (
    Column,
    Integer,
    String,
    Boolean,
    DateTime,
    ForeignKey,
    Enum,
    Float,
)
from sqlalchemy.orm import relationship
import enum

from .db import Base


class UserRole(str, enum.Enum):
    admin = "admin"
    cashier = "cashier"


class User(Base):
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    username = Column(String(50), unique=True, index=True, nullable=False)
    password_hash = Column(String(255), nullable=False)
    role = Column(Enum(UserRole), nullable=False, default=UserRole.cashier)
    active = Column(Boolean, default=True)


class Category(Base):
    __tablename__ = "categories"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(100), unique=True, nullable=False)


class Supplier(Base):
    __tablename__ = "suppliers"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(150), nullable=False)
    vat_number = Column(String(30), nullable=True)
    phone = Column(String(50), nullable=True)
    email = Column(String(150), nullable=True)


class ProductUnit(str, enum.Enum):
    unit = "unit"
    weight = "weight"


class Product(Base):
    __tablename__ = "products"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(150), nullable=False)
    code = Column(String(50), unique=True, index=True, nullable=False)
    category_id = Column(Integer, ForeignKey("categories.id"), nullable=False)
    unit_type = Column(Enum(ProductUnit), nullable=False)
    price_gross_cents = Column(Integer, nullable=False)
    vat_rate = Column(Float, nullable=False)
    active = Column(Boolean, default=True)

    category = relationship("Category")
    suppliers = relationship("ProductSupplier", back_populates="product")


class ProductSupplier(Base):
    __tablename__ = "product_suppliers"

    id = Column(Integer, primary_key=True, index=True)
    product_id = Column(Integer, ForeignKey("products.id"), nullable=False)
    supplier_id = Column(Integer, ForeignKey("suppliers.id"), nullable=False)
    purchase_price_cents = Column(Integer, nullable=False)

    product = relationship("Product", back_populates="suppliers")
    supplier = relationship("Supplier")


class CashSession(Base):
    __tablename__ = "cash_sessions"

    id = Column(Integer, primary_key=True, index=True)
    opened_at = Column(DateTime, default=datetime.utcnow, nullable=False)
    closed_at = Column(DateTime, nullable=True)
    opening_amount_cents = Column(Integer, nullable=False)
    closing_amount_cents = Column(Integer, nullable=True)
    expected_amount_cents = Column(Integer, nullable=True)
    difference_cents = Column(Integer, nullable=True)
    opened_by_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    closed_by_id = Column(Integer, ForeignKey("users.id"), nullable=True)
    active = Column(Boolean, default=True)

    opened_by = relationship("User", foreign_keys=[opened_by_id])
    closed_by = relationship("User", foreign_keys=[closed_by_id])
    receipts = relationship("Receipt", back_populates="cash_session")


class ReceiptStatus(str, enum.Enum):
    issued = "issued"
    cancelled = "cancelled"


class PaymentMethod(str, enum.Enum):
    cash = "cash"
    card = "card"


class Receipt(Base):
    __tablename__ = "receipts"

    id = Column(Integer, primary_key=True, index=True)
    cash_session_id = Column(Integer, ForeignKey("cash_sessions.id"), nullable=False)
    number = Column(Integer, nullable=False)
    created_at = Column(DateTime, default=datetime.utcnow, nullable=False)
    operator_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    status = Column(Enum(ReceiptStatus), default=ReceiptStatus.issued, nullable=False)
    total_net_cents = Column(Integer, nullable=False)
    total_tax_cents = Column(Integer, nullable=False)
    total_gross_cents = Column(Integer, nullable=False)
    table_label = Column(String(50), nullable=True)
    eat_in = Column(Boolean, default=False)

    cash_session = relationship("CashSession", back_populates="receipts")
    operator = relationship("User")
    items = relationship("ReceiptItem", back_populates="receipt")
    payments = relationship("Payment", back_populates="receipt")


class ReceiptItem(Base):
    __tablename__ = "receipt_items"

    id = Column(Integer, primary_key=True, index=True)
    receipt_id = Column(Integer, ForeignKey("receipts.id"), nullable=False)
    product_id = Column(Integer, ForeignKey("products.id"), nullable=False)
    quantity = Column(Float, nullable=False)
    unit_price_gross_cents = Column(Integer, nullable=False)
    discount_gross_cents = Column(Integer, nullable=False, default=0)
    total_net_cents = Column(Integer, nullable=False)
    total_tax_cents = Column(Integer, nullable=False)
    total_gross_cents = Column(Integer, nullable=False)

    receipt = relationship("Receipt", back_populates="items")
    product = relationship("Product")


class Payment(Base):
    __tablename__ = "payments"

    id = Column(Integer, primary_key=True, index=True)
    receipt_id = Column(Integer, ForeignKey("receipts.id"), nullable=False)
    method = Column(Enum(PaymentMethod), nullable=False)
    amount_cents = Column(Integer, nullable=False)

    receipt = relationship("Receipt", back_populates="payments")
