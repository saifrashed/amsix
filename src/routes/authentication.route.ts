import express from "express";
export const authenticationRouter = express.Router();
import {
  logoutController,
  loginController,
  getUserController,
  registerController,
} from "../controllers/authentication.controller";
// 8. On the server side, you can also list all registered sessions using the
//    getSessionIdFromStorageAll function.
authenticationRouter.get("/get-user", getUserController);

authenticationRouter.post("/login", loginController);

authenticationRouter.post("/register", registerController);

authenticationRouter.post("/logout", logoutController);
