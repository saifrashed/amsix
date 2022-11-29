import express from "express";
import {validateToken} from "../middleware/authentication.middleware";
import {
    deleteItemController,
    readAllItemsController,
    uploadItemController
} from "../controllers/item.controller";

export const itemRouter = express.Router();

itemRouter.post("/upload/", validateToken, uploadItemController)

itemRouter.get("/read-all/", validateToken, readAllItemsController)

itemRouter.delete("/delete/:id", validateToken, deleteItemController)