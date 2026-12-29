export const enterAsGuestOperation = (players, session) => async () => session.remember(await players.createGuest());

export const registerOperation = (users, session) => async user => session.remember(await users.register(user));

export const loginOperation = (users, session) => async credentials => session.remember(await users.login(credentials));

export const updateProfileOperation = (users, session) => async profile =>
    session.remember(await users.update(session.current().id, profile));

export const closeAccountOperation = (users, session) => async ({password}) => {
    await users.remove(session.current().id, password);
    session.forget();
};
