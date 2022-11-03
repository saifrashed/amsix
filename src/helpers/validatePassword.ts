export const validatePassword = (value: string) => {
  let error;
  // TODO decide on password validation regex
  if (!/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,}$/i.test(value)) {
    error = "Invalid password";
  }
  return error;
};
