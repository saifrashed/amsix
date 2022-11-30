import express from "express";
import {
  createPermissionService,
  getPermissionService,
} from "../services/permission.service";

export async function createPermissionController(
  req: express.Request,
  res: express.Response,
  next: express.NextFunction
) {
  try {
    const newPermission = await createPermissionService(req.body);

    res.status(200).send(newPermission);
  } catch (err: any) {
    console.error(`Err while getting`, err.message);
    next(err);
  }
}

export async function getPermissionController(
  req: express.Request,
  res: express.Response,
  next: express.NextFunction
) {
  try {
    const foundPermission = await getPermissionService(req.body);

    res.status(200).send(foundPermission);
  } catch (err: any) {
    console.error(`Err while getting`, err.message);
    next(err);
  }
}
