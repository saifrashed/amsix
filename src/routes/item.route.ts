import express from "express";
import { validateToken } from "../middleware/authentication.middleware";
import {
  deleteItemController,
  uploadItemController,
} from "../controllers/item.controller";

const upload = require("../utils/multer");

export const itemRouter = express.Router();

itemRouter.post("/upload/", upload.single("file"), uploadItemController);

itemRouter.delete("/delete/:id", validateToken, deleteItemController);
