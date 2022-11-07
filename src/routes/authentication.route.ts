import express from "express";
export const authenticationRouter = express.Router();
import {
  loginController,
  getUserController,
  registerController,
} from "../controllers/authentication.controller";
import { validateToken } from "../middleware/authentication.middleware";

authenticationRouter.get("/get-user", validateToken, getUserController);

authenticationRouter.post("/login", loginController);

authenticationRouter.post("/register", registerController);
