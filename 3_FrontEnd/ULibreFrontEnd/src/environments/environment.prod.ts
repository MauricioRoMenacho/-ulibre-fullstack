// En despliegue con Docker el backend se publica en el puerto 9090.
export const environment = {
  production: true,
  apiBaseUrl: 'http://localhost:9090',
  apiPrefix: '/ULibreBE/api'
};
