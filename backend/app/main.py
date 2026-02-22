from fastapi import FastAPI

from .db import Base, engine
from .routers import auth, products, receipts, sessions, reports


Base.metadata.create_all(bind=engine)

app = FastAPI(title="ECFoP Bakery POS API")

app.include_router(auth.router)
app.include_router(products.router)
app.include_router(receipts.router)
app.include_router(sessions.router)
app.include_router(reports.router)
