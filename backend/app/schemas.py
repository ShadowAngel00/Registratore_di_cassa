from datetime import datetime
from typing import List, Optional

from pydantic import BaseModel

from .models import PaymentMethod, ProductUnit, ReceiptStatus, UserRole


class Token(BaseModel):
    access_token: str
    token_type: str


class TokenData(BaseModel):
    username: Optional[str] = None


class UserBase(BaseModel):
    username: str


class UserCreate(UserBase):
    password: str
    role: UserRole = UserRole.cashier


class UserRead(UserBase):
    id: int
    role: UserRole
    active: bool

    class Config:
        from_attributes = True


class CategoryBase(BaseModel):
    name: str


class CategoryRead(CategoryBase):
    id: int

    class Config:
        from_attributes = True


class ProductBase(BaseModel):
    name: str
    code: str
    category_id: int
    unit_type: ProductUnit
    price_gross_cents: int
    vat_rate: float
    active: bool = True


class ProductCreate(ProductBase):
    pass


class ProductRead(ProductBase):
    id: int
    category: CategoryRead

    class Config:
        from_attributes = True


class CashSessionOpen(BaseModel):
    opening_amount_cents: int


class CashSessionClose(BaseModel):
    closing_amount_cents: int


class CashSessionRead(BaseModel):
    id: int
    opened_at: datetime
    closed_at: Optional[datetime]
    opening_amount_cents: int
    closing_amount_cents: Optional[int]
    expected_amount_cents: Optional[int]
    difference_cents: Optional[int]
    active: bool

    class Config:
        from_attributes = True


class ReceiptItemCreate(BaseModel):
    product_id: int
    quantity: float
    unit_price_gross_cents: int
    discount_gross_cents: int = 0
    vat_rate: float


class PaymentCreate(BaseModel):
    method: PaymentMethod
    amount_cents: int


class ReceiptCreate(BaseModel):
    cash_session_id: int
    operator_id: int
    table_label: Optional[str] = None
    eat_in: bool = False
    items: List[ReceiptItemCreate]
    payments: List[PaymentCreate]


class ReceiptItemRead(BaseModel):
    id: int
    product_id: int
    quantity: float
    unit_price_gross_cents: int
    discount_gross_cents: int
    total_net_cents: int
    total_tax_cents: int
    total_gross_cents: int

    class Config:
        from_attributes = True


class PaymentRead(BaseModel):
    id: int
    method: PaymentMethod
    amount_cents: int

    class Config:
        from_attributes = True


class ReceiptRead(BaseModel):
    id: int
    cash_session_id: int
    number: int
    created_at: datetime
    operator_id: int
    status: ReceiptStatus
    total_net_cents: int
    total_tax_cents: int
    total_gross_cents: int
    table_label: Optional[str]
    eat_in: bool
    items: List[ReceiptItemRead]
    payments: List[PaymentRead]

    class Config:
        from_attributes = True


class DailyReport(BaseModel):
    date: datetime
    total_receipts: int
    total_gross_cents: int
    total_cash_cents: int
    total_card_cents: int
