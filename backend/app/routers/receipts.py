from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session

from .. import schemas
from ..crud import receipts as crud_receipts
from ..deps import get_current_user, get_db


router = APIRouter(prefix="/receipts", tags=["receipts"])


@router.post("/", response_model=schemas.ReceiptRead)
def create_receipt(
    receipt_in: schemas.ReceiptCreate,
    db: Session = Depends(get_db),
    current_user=Depends(get_current_user),
) -> schemas.ReceiptRead:
    try:
        receipt = crud_receipts.create_receipt(db, receipt_in)
        return receipt
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc
