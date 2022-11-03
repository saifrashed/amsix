import express from "express";

export async function login(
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

export async function logout(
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

export async function getUser(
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
