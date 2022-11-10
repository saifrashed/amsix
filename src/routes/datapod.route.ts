import express from "express";
import {validateToken} from "../middleware/authentication.middleware";

import {createDatapodController, deleteDatapodController, readDatapodController, updateDatapodController} from "../controllers/datapod.controller";

export const datapodRouter = express.Router();

datapodRouter.get("/:id", validateToken, readDatapodController);

datapodRouter.post("/", validateToken, createDatapodController);

datapodRouter.put("/", validateToken, updateDatapodController);

datapodRouter.delete("/", validateToken, deleteDatapodController);
