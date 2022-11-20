import { PrismaClient } from "@prisma/client";
const prisma = new PrismaClient();
main()
  .then(async () => {
    await prisma.$disconnect();
  })
  .catch(async (e) => {
    console.error(e);
    await prisma.$disconnect();
    process.exit(1);
  });

async function main() {
  const bram = await prisma.user.upsert({
    where: { email: "alice@prisma.io" },
    update: {},
    create: {
      email: "Bram@prisma.io",
      hash: "ExamplePassword1",
    },
  });
  const bob = await prisma.user.upsert({
    where: { email: "bob@prisma.io" },
    update: {},
    create: {
      email: "bob@prisma.io",
      hash: "ExamplePassword1",
    },
  });
  const saif = await prisma.user.upsert({
    where: { email: "saif@prisma.io" },
    update: {},
    create: {
      email: "saif@prisma.io",
      hash: "ExamplePassword1",
    },
  });
  const tico = await prisma.user.upsert({
    where: { email: "tico@prisma.io" },
    update: {},
    create: {
      email: "tico@prisma.io",
      hash: "ExamplePassword1",
    },
  });

  if (bram) {
    const datapod = await prisma.datapod.create({
      data: {
        title: "Spotify",
        description: "My private songs",
        userId: bram.id,
      },
    });
  }
  if (saif) {
    const datapod = await prisma.datapod.create({
      data: {
        title: "Youtube",
        description: "My most watched videos",
        userId: saif.id,
      },
    });
  }
  if (bob) {
    const datapod = await prisma.datapod.create({
      data: {
        title: "Passwords",
        description: "My password vault",
        userId: bob.id,
      },
    });
  }
  if (tico) {
    const datapod = await prisma.datapod.create({
      data: {
        title: "Gymtrackings",
        description: "I like to keep notes of my progress",
        userId: tico.id,
      },
    });
  }
}
