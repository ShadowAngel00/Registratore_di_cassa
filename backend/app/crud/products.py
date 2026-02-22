from typing import List, Optional

from sqlalchemy.orm import Session

from .. import models, schemas


def get_products(db: Session) -> List[models.Product]:
    return (
        db.query(models.Product)
        .filter(models.Product.active == True)  # noqa: E712
        .all()
    )


def get_product_by_code(db: Session, code: str) -> Optional[models.Product]:
    return db.query(models.Product).filter(models.Product.code == code).first()


def create_product(db: Session, product_in: schemas.ProductCreate) -> models.Product:
    product = models.Product(**product_in.model_dump())
    db.add(product)
    db.commit()
    db.refresh(product)
    return product
