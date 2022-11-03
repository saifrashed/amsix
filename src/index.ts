import { Prisma, PrismaClient } from "@prisma/client";
import express from "express";
import { authenticationRouter } from "./routes/authentication.route";
import * as dotenv from "dotenv";
dotenv.config();

export const prisma = new PrismaClient();
const app = express();

app.use(express.json());

app.use("/auth", authenticationRouter);

const server = app.listen(process.env.PORT, () =>
  console.log(`
🚀 Server ready at: http://localhost:${process.env.PORT}`)
);
