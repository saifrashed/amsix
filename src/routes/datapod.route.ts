import express from "express";
import {validateToken} from "../middleware/authentication.middleware";

import {
    createDatapodController,
    deleteDatapodController,
    readDatapodController,
    updateDatapodController
} from "../controllers/datapod.controller";

export const datapodRouter = express.Router();


datapodRouter.post("/create-datapod", validateToken, createDatapodController);

datapodRouter.get("/read-datapod/:id", validateToken, readDatapodController);

datapodRouter.put("/update-datapod/:id", validateToken, updateDatapodController);

datapodRouter.delete("/delete-datapod/:id", validateToken, deleteDatapodController);
