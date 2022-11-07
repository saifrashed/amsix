import express from "express";
export const authenticationRouter = express.Router();
import {
  logoutController,
  loginController,
  getUserController,
  registerController,
} from "../controllers/authentication.controller";
import { validateToken } from "../middleware/authentication.middleware";
// 8. On the server side, you can also list all registered sessions using the
//    getSessionIdFromStorageAll function.
authenticationRouter.get("/get-user", validateToken, getUserController);

authenticationRouter.post("/login", loginController);

authenticationRouter.post("/register", registerController);

authenticationRouter.post("/logout", logoutController);
