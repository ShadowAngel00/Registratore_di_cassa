from datetime import date

from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from .. import schemas
from ..crud import reports as crud_reports
from ..deps import get_current_user, get_db


router = APIRouter(prefix="/reports", tags=["reports"])


@router.get("/daily", response_model=schemas.DailyReport)
def daily_report(
    day: date, db: Session = Depends(get_db), current_user=Depends(get_current_user)
) -> schemas.DailyReport:
    return crud_reports.get_daily_report(db, day)
