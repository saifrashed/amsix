import express from "express";
import { validateToken } from "../middleware/authentication.middleware";

import {
  createPermissionController,
  getPermissionController,
} from "../controllers/permission.controller";

export const permissionRouter = express.Router();

permissionRouter.post(
  "/create-permission",
  validateToken,
  createPermissionController
);

permissionRouter.get(
  "/get-permission/",
  validateToken,
  getPermissionController
);
