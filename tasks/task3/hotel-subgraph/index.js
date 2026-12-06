import { ApolloServer } from '@apollo/server';
import { startStandaloneServer } from '@apollo/server/standalone';
import { buildSubgraphSchema } from '@apollo/subgraph';
import gql from 'graphql-tag';

const MONOLITH_BASE_URL =
    process.env.MONOLITH_BASE_URL || 'http://localhost:8080';

// Получение отеля из REST API монолита
async function getHotelById(id) {
  const response = await fetch(
      `${MONOLITH_BASE_URL}/api/hotels/${encodeURIComponent(id)}`
  );

  if (response.status === 404) {
    return null;
  }

  if (!response.ok) {
    throw new Error(`Ошибка Hotel API: HTTP ${response.status}`);
  }

  const hotel = await response.json();

  // Преобразуем REST-модель в GraphQL-модель
  return {
    id: String(hotel.id),
    name: hotel.name ?? null,
    city: hotel.city ?? null,
    description: hotel.description ?? null,
    rating: hotel.rating ?? null,
    operational: hotel.operational ?? null,
    fullyBooked: hotel.fullyBooked ?? null,
  };
}

const typeDefs = gql`
  type Hotel @key(fields: "id") {
    id: ID!
    name: String
    city: String
    description: String
    rating: Float
    operational: Boolean
    fullyBooked: Boolean
  }

  type Query {
    hotelsByIds(ids: [ID!]!): [Hotel]
  }
`;

const resolvers = {
  Hotel: {
    // Получение отеля по ID при Federation-запросе
    __resolveReference: async ({ id }) => {
      return getHotelById(id);
    },
  },

  Query: {
    // Получение нескольких отелей по списку ID
    hotelsByIds: async (_, { ids }) => {
      return Promise.all(ids.map(id => getHotelById(id)));
    },
  },
};

const server = new ApolloServer({
  schema: buildSubgraphSchema([{ typeDefs, resolvers }]),
});

startStandaloneServer(server, {
  listen: { port: 4002 },
}).then(() => {
  console.log('✅ Hotel subgraph ready at http://localhost:4002/');
});