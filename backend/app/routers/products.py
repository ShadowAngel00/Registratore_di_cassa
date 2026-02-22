from typing import List

from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from .. import schemas
from ..crud import products as crud_products
from ..deps import get_current_user, get_db


router = APIRouter(prefix="/products", tags=["products"])


@router.get("/", response_model=List[schemas.ProductRead])
def list_products(
    db: Session = Depends(get_db), current_user=Depends(get_current_user)
) -> List[schemas.ProductRead]:
    return crud_products.get_products(db)


@router.post("/", response_model=schemas.ProductRead)
def create_product(
    product_in: schemas.ProductCreate,
    db: Session = Depends(get_db),
    current_user=Depends(get_current_user),
) -> schemas.ProductRead:
    return crud_products.create_product(db, product_in)
