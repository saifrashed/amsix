import express from "express";
import {validateToken} from "../middleware/authentication.middleware";

import {createDatapodController, deleteDatapodController, readDatapodController, updateDatapodController} from "../controllers/datapod.controller";

export const datapodRouter = express.Router();


datapodRouter.post("/", validateToken, createDatapodController);

datapodRouter.get("/:id", validateToken, readDatapodController);

datapodRouter.put("/:id", validateToken, updateDatapodController);

datapodRouter.delete("/:id", validateToken, deleteDatapodController);
