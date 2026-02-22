from typing import Optional

from sqlalchemy.orm import Session

from .. import models, schemas


def get_active_session(db: Session) -> Optional[models.CashSession]:
    return (
        db.query(models.CashSession)
        .filter(models.CashSession.active == True)  # noqa: E712
        .first()
    )


def open_session(
    db: Session, user_id: int, session_in: schemas.CashSessionOpen
) -> models.CashSession:
    active = get_active_session(db)
    if active:
        return active
    session = models.CashSession(
        opening_amount_cents=session_in.opening_amount_cents,
        opened_by_id=user_id,
        active=True,
    )
    db.add(session)
    db.commit()
    db.refresh(session)
    return session


def close_session(
    db: Session, user_id: int, session_id: int, close_in: schemas.CashSessionClose
) -> models.CashSession:
    session = (
        db.query(models.CashSession)
        .filter(models.CashSession.id == session_id)
        .first()
    )
    if not session or not session.active:
        raise ValueError("Session not active")
    total_receipts = sum(r.total_gross_cents for r in session.receipts)
    expected = session.opening_amount_cents + total_receipts
    difference = close_in.closing_amount_cents - expected
    session.closing_amount_cents = close_in.closing_amount_cents
    session.expected_amount_cents = expected
    session.difference_cents = difference
    session.active = False
    session.closed_by_id = user_id
    db.commit()
    db.refresh(session)
    return session
