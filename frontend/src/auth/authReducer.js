export const initialAuthState = {
  token: null,
  isAuthenticated: false,
};

export function authReducer(state, action) {
  if (action.type === "login") {
    return {
      token: action.token,
      isAuthenticated: true,
    };
  }

  if (action.type === "logout") {
    return initialAuthState;
  }

  return state;
}