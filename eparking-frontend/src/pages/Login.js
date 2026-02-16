import React from "react";

const Login = () => {
    const handleGoogleLogin = () => {
        window.location.href = "http://localhost:8080/oauth2/authorization/google";
    };

    return (
        <div className="h-screen flex items-center justify-center bg-gray-100">
            <div className="bg-white p-6 rounded-lg shadow-lg w-96">
                <h2 className="text-2xl font-bold mb-6 text-center">Welcome</h2>

                <button
                    onClick={handleGoogleLogin}
                    className="w-full flex items-center justify-center bg-red-500 text-white p-2 rounded hover:bg-red-600 transition"
                >
                    <img
                        src="https://developers.google.com/identity/images/g-logo.png"
                        alt="Google"
                        className="w-5 h-5 mr-2"
                    />
                    Sign in with Google
                </button>
            </div>
        </div>
    );
};

export default Login;
