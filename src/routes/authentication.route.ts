import express from "express";
export const router = express.Router();
import {
  login,
  logout,
  getUser,
} from "../controllers/authentication.controller";
// 8. On the server side, you can also list all registered sessions using the
//    getSessionIdFromStorageAll function.
router.get("/get-user", getUser);

router.get("/login", login);

router.get("/logout", logout);
