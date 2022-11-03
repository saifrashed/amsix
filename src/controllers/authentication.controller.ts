import express from "express";
import {
  loginService,
  logoutService,
  registerService,
  getUserService,
} from "../services/authentication.service";
export async function loginController(
  req: express.Request,
  res: express.Response,
  next: express.NextFunction
) {
  try {
    // TODO
  } catch (err: any) {
    console.error(`Err while login`, err.message);
    next(err);
  }
}

export async function logoutController(
  req: express.Request,
  res: express.Response,
  next: express.NextFunction
) {
  try {
    // TODO
  } catch (err: any) {
    console.error(`Err while logout`, err.message);
    next(err);
  }
}

export async function getUserController(
  req: express.Request,
  res: express.Response,
  next: express.NextFunction
) {
  try {
    // TODO
  } catch (err: any) {
    console.error(`Err while getting`, err.message);
    next(err);
  }
}

export async function registerController(
  req: express.Request,
  res: express.Response,
  next: express.NextFunction
) {
  console.log("REQ!", req.body);
  const email = req.body.email;
  const password = req.body.password;
  try {
    const result = await registerService(email, password);
    res.send(result);
  } catch (err: any) {
    console.error(`Err while getting`, err.message);
    next(err);
  }
}
