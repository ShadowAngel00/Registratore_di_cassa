from sqlalchemy.orm import Session

from .. import models, schemas


def _compute_item_totals(
    quantity: float,
    unit_price_gross_cents: int,
    discount_gross_cents: int,
    vat_rate: float,
) -> tuple[int, int, int]:
    gross = int(quantity * unit_price_gross_cents) - discount_gross_cents
    net = int(gross / (1 + vat_rate))
    tax = gross - net
    return net, tax, gross


def create_receipt(db: Session, receipt_in: schemas.ReceiptCreate) -> models.Receipt:
    last_receipt = (
        db.query(models.Receipt)
        .filter(models.Receipt.cash_session_id == receipt_in.cash_session_id)
        .order_by(models.Receipt.number.desc())
        .first()
    )
    next_number = 1 if not last_receipt else last_receipt.number + 1

    total_net = 0
    total_tax = 0
    total_gross = 0

    receipt = models.Receipt(
        cash_session_id=receipt_in.cash_session_id,
        number=next_number,
        operator_id=receipt_in.operator_id,
        table_label=receipt_in.table_label,
        eat_in=receipt_in.eat_in,
    )
    db.add(receipt)
    db.flush()

    for item_in in receipt_in.items:
        net, tax, gross = _compute_item_totals(
            quantity=item_in.quantity,
            unit_price_gross_cents=item_in.unit_price_gross_cents,
            discount_gross_cents=item_in.discount_gross_cents,
            vat_rate=item_in.vat_rate,
        )
        total_net += net
        total_tax += tax
        total_gross += gross
        item = models.ReceiptItem(
            receipt_id=receipt.id,
            product_id=item_in.product_id,
            quantity=item_in.quantity,
            unit_price_gross_cents=item_in.unit_price_gross_cents,
            discount_gross_cents=item_in.discount_gross_cents,
            total_net_cents=net,
            total_tax_cents=tax,
            total_gross_cents=gross,
        )
        db.add(item)

    total_payments = 0
    for pay_in in receipt_in.payments:
        total_payments += pay_in.amount_cents
        payment = models.Payment(
            receipt_id=receipt.id,
            method=pay_in.method,
            amount_cents=pay_in.amount_cents,
        )
        db.add(payment)

    if total_payments != total_gross:
        raise ValueError("Payments do not match receipt total")

    receipt.total_net_cents = total_net
    receipt.total_tax_cents = total_tax
    receipt.total_gross_cents = total_gross

    db.commit()
    db.refresh(receipt)
    return receipt
