import express from "express";
import { validateToken } from "../middleware/authentication.middleware";
import {uploadProfilePictureController} from "../controllers/profile.controller";

export const profileRouter = express.Router();

const upload = require("../utils/multer");

profileRouter.post("/upload-profile-picture/", upload.single("file"), validateToken, uploadProfilePictureController);