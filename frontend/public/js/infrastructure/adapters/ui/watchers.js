export const watchGame = async (refresh, notice, isFinished) => {
    const isOnline = await refresh().then(() => true, () => false);
    notice.textContent = isOnline ? "" : "Connection lost. Trying again...";
    if (!isFinished()) setTimeout(() => watchGame(refresh, notice, isFinished), 1000);
};

export const watchFriend = async (isFriendConnected, notice, isFinished) => {
    const isConnected = isFinished() || await isFriendConnected().catch(() => true);
    notice.textContent = isConnected ? "" : "Your friend is disconnected";
    if (!isFinished()) setTimeout(() => watchFriend(isFriendConnected, notice, isFinished), 5000);
};
