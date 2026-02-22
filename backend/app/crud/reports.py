from datetime import date, datetime

from sqlalchemy import func
from sqlalchemy.orm import Session

from .. import models, schemas


def get_daily_report(db: Session, day: date) -> schemas.DailyReport:
    start = datetime.combine(day, datetime.min.time())
    end = datetime.combine(day, datetime.max.time())

    total_receipts = (
        db.query(func.count(models.Receipt.id))
        .filter(
            models.Receipt.created_at >= start,
            models.Receipt.created_at <= end,
            models.Receipt.status == models.ReceiptStatus.issued,
        )
        .scalar()
    )

    total_gross = (
        db.query(func.coalesce(func.sum(models.Receipt.total_gross_cents), 0))
        .filter(
            models.Receipt.created_at >= start,
            models.Receipt.created_at <= end,
            models.Receipt.status == models.ReceiptStatus.issued,
        )
        .scalar()
    )

    total_cash = (
        db.query(func.coalesce(func.sum(models.Payment.amount_cents), 0))
        .join(models.Receipt)
        .filter(
            models.Receipt.created_at >= start,
            models.Receipt.created_at <= end,
            models.Receipt.status == models.ReceiptStatus.issued,
            models.Payment.method == models.PaymentMethod.cash,
        )
        .scalar()
    )

    total_card = (
        db.query(func.coalesce(func.sum(models.Payment.amount_cents), 0))
        .join(models.Receipt)
        .filter(
            models.Receipt.created_at >= start,
            models.Receipt.created_at <= end,
            models.Receipt.status == models.ReceiptStatus.issued,
            models.Payment.method == models.PaymentMethod.card,
        )
        .scalar()
    )

    return schemas.DailyReport(
        date=start,
        total_receipts=total_receipts,
        total_gross_cents=total_gross,
        total_cash_cents=total_cash,
        total_card_cents=total_card,
    )
