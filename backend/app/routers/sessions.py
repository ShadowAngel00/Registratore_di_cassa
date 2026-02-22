from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session

from .. import schemas
from ..crud import sessions as crud_sessions
from ..deps import get_current_user, get_db


router = APIRouter(prefix="/cash-sessions", tags=["cash_sessions"])


@router.post("/open", response_model=schemas.CashSessionRead)
def open_cash_session(
    session_in: schemas.CashSessionOpen,
    db: Session = Depends(get_db),
    current_user=Depends(get_current_user),
) -> schemas.CashSessionRead:
    session = crud_sessions.open_session(db, current_user.id, session_in)
    return session


@router.post("/{session_id}/close", response_model=schemas.CashSessionRead)
def close_cash_session(
    session_id: int,
    close_in: schemas.CashSessionClose,
    db: Session = Depends(get_db),
    current_user=Depends(get_current_user),
) -> schemas.CashSessionRead:
    try:
        session = crud_sessions.close_session(db, current_user.id, session_id, close_in)
        return session
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc
