import express from "express";
import { validateToken } from "../middleware/authentication.middleware";
import {editUserController, uploadProfilePictureController} from "../controllers/profile.controller";

export const profileRouter = express.Router();

const upload = require("../utils/multer");

profileRouter.post("/edit-user", validateToken, editUserController);

profileRouter.post("/upload-profile-picture/", upload.single("file"), validateToken, uploadProfilePictureController);