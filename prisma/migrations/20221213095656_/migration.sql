/*
  Warnings:

  - You are about to drop the column `displayName` on the `User` table. All the data in the column will be lost.

*/
-- RedefineTables
PRAGMA foreign_keys=OFF;
CREATE TABLE "new_User" (
    "id" INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    "createdAt" DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updatedAt" DATETIME NOT NULL,
    "email" TEXT NOT NULL,
    "hash" TEXT NOT NULL,
    "firstName" TEXT,
    "lastName" TEXT,
    "zip" TEXT,
    "city" TEXT,
    "state" TEXT,
    "profilePicture" TEXT
);
INSERT INTO "new_User" ("city", "createdAt", "email", "firstName", "hash", "id", "lastName", "profilePicture", "state", "updatedAt", "zip") SELECT "city", "createdAt", "email", "firstName", "hash", "id", "lastName", "profilePicture", "state", "updatedAt", "zip" FROM "User";
DROP TABLE "User";
ALTER TABLE "new_User" RENAME TO "User";
CREATE UNIQUE INDEX "User_email_key" ON "User"("email");
PRAGMA foreign_key_check;
PRAGMA foreign_keys=ON;
