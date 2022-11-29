import express from "express";
import {readDatapodService} from "../services/datapod.service";

export async function uploadItemController(
    req: express.Request,
    res: express.Response,
    next: express.NextFunction
) {
    try {


    } catch (err: any) {
        console.error(`Err while getting`, err.message);
        next(err);
    }
}

export async function readAllItemsController(
    req: express.Request,
    res: express.Response,
    next: express.NextFunction
) {
    try {


    } catch (err: any) {
        console.error(`Err while getting`, err.message);
        next(err);
    }

}

export async function deleteItemController(
    req: express.Request,
    res: express.Response,
    next: express.NextFunction
) {
    try {


    } catch (err: any) {
        console.error(`Err while getting`, err.message);
        next(err);
    }
}