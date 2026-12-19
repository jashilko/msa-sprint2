import { ApolloServer } from '@apollo/server';
import { startStandaloneServer } from '@apollo/server/standalone';
import { buildSubgraphSchema } from '@apollo/subgraph';
import gql from 'graphql-tag';
import { GraphQLError } from 'graphql';

import * as grpc from '@grpc/grpc-js';
import * as protoLoader from '@grpc/proto-loader';

import path from 'node:path';
import { fileURLToPath } from 'node:url';

// Загружаем protobuf-контракт
const __dirname = path.dirname(fileURLToPath(import.meta.url));

const packageDefinition = protoLoader.loadSync(
    path.join(__dirname, 'booking.proto'),
    {
      longs: String,
      enums: String,
      defaults: true,
      oneofs: true
    }
);

const proto = grpc.loadPackageDefinition(packageDefinition);

// Создаём gRPC-клиент
const host = process.env.BOOKING_GRPC_HOST || 'localhost';
const port = process.env.BOOKING_GRPC_PORT || '9090';

const bookingClient = new proto.booking.BookingService(
    `${host}:${port}`,
    grpc.credentials.createInsecure()
);

// Получение бронирований по пользователю
function listBookings(userId) {
  return new Promise((resolve, reject) => {
    bookingClient.listBookings(
        { userId },
        (error, response) => {
          if (error) {
            return reject(error);
          }

          resolve(
              (response.bookings ?? []).map(toGraphQLBooking)
          );
        }
    );
  });
}

// Преобразование модели gRPC в модель GraphQL
function toGraphQLBooking(grpcBooking) {
  return {
    id: String(grpcBooking.id),
    userId: grpcBooking.userId,
    hotelId: grpcBooking.hotelId,
    promoCode: grpcBooking.promoCode || null,
    discountPercent: Number(grpcBooking.discountPercent ?? 0),
  };
}

const typeDefs = gql`
  type Booking @key(fields: "id") {
    id: ID!
    userId: String!
    hotelId: String!
    promoCode: String
    discountPercent: Float
    hotel: Hotel
  }

  extend type Hotel @key(fields: "id") {
    id: ID! @external
  }

  type Query {
    bookingsByUser(userId: String!): [Booking]
  }
`;

const resolvers = {
  Query: {
    bookingsByUser: async (_, { userId }, { req }) => {
      const currentUserId = req.headers['userid'];

      // Проверка доступа к бронированиям
      if (!currentUserId || currentUserId !== userId) {
        console.warn(
            `Access denied: userid=${currentUserId}, requested userId=${userId}`
        );

        throw new GraphQLError(
            'Access denied: you can only view your own bookings',
            {
              extensions: {
                code: 'FORBIDDEN',
              },
            }
        );
      }

      try {
        const bookings = await listBookings(userId);

        console.log(
            `Получено бронирований для ${userId}: ${bookings.length}`
        );

        return bookings;
      } catch (error) {
        console.error('Ошибка gRPC Booking Service:', error);
        throw new Error('Booking Service недоступен');
      }
    },
  },

  Booking: {
    hotel: (booking) => ({
      __typename: 'Hotel',
      id: booking.hotelId,
    }),
  },
};;

const server = new ApolloServer({
  schema: buildSubgraphSchema([{ typeDefs, resolvers }]),
});

startStandaloneServer(server, {
  listen: { port: 4001 },
  context: async ({ req }) => ({ req }),
}).then(() => {
  console.log('✅ Booking subgraph ready at http://localhost:4001/');
});