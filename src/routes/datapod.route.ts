import express from "express";
import { validateToken } from "../middleware/authentication.middleware";

import {
  createDatapodController,
  getOneDatapodController,
  getMyDatapodsController,
  getSharedDatapodsController,
} from "../controllers/datapod.controller";

export const datapodRouter = express.Router();

datapodRouter.post("/create-datapod", validateToken, createDatapodController);

datapodRouter.get(
  "/get-one-datapod/:id",
  validateToken,
  getOneDatapodController
);

datapodRouter.get("/get-my-datapods", validateToken, getMyDatapodsController);
datapodRouter.get(
  "/get-shared-datapods",
  validateToken,
  getSharedDatapodsController
);

// datapodRouter.put(
//   "/update-datapod/:id",
//   validateToken,
//   updateDatapodController
// );

// datapodRouter.delete(
//   "/delete-datapod/:id",
//   validateToken,
//   deleteDatapodController
// );

// datapodRouter.get(
//   "/read-my-datapods/:id",
//   validateToken,
//   readMyDatapodsController
// );

// datapodRouter.get(
//   "/read-shared-datapods/:id",
//   validateToken,
//   readDatapodsOnUserController
// );

// datapodRouter.post(
//   "/add-member/:datapodId",
//   validateToken,
//   addMemberOnDatapodController
// );

// datapodRouter.get(
//   "/read-members/:datapodId",
//   validateToken,
//   readMembersOnDatapodController
// );

// datapodRouter.delete(
//   "/delete-member/:datapodId",
//   validateToken,
//   deleteMemberOnDatapodController
// );
