import express from "express";
import { validateToken } from "../middleware/authentication.middleware";
import {
  deleteItemController,
  uploadItemController,
} from "../controllers/item.controller";

export const itemRouter = express.Router();

itemRouter.post("/upload/", validateToken, uploadItemController);

itemRouter.delete("/delete/:id", validateToken, deleteItemController);
